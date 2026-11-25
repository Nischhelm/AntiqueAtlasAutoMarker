package antiqueatlasautomarker.features.biomedetector.rules;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.BiomeDetectorConfig;
import antiqueatlasautomarker.config.data.DetectorRule;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Compiles the rulesets of BiomeDetectorConfig on first use */
public class BiomeDetectorRules {
    private static final Set<String> BUILT_IN_TYPES = new HashSet<>(Arrays.asList("BIOME", "BIOME_TYPE", "BLOCK", "BELOW_GROUND"));
    private static final Map<String, Function<DetectorRule.Condition, RuleBasedBiomeDetector.Condition>> CUSTOM_TYPES = new ConcurrentHashMap<>();
    private static volatile Map<String, RuleBasedBiomeDetector> detectors = null;

    public static boolean isBuiltInType(String type) {
        return BUILT_IN_TYPES.contains(type.toUpperCase(Locale.ROOT));
    }

    /** The factory gets called once per condition of that type in the config. Negate is applied afterwards */
    public static void registerConditionType(String type, Function<DetectorRule.Condition, RuleBasedBiomeDetector.Condition> factory) {
        CUSTOM_TYPES.put(type.toUpperCase(Locale.ROOT), factory);
        invalidate();
    }

    public static void invalidate() {
        detectors = null;
    }

    /** null if Antique Atlas detection should be used */
    @Nullable
    public static RuleBasedBiomeDetector getForDimension(int dimension) {
        Map<String, RuleBasedBiomeDetector> compiled = detectors;
        if (compiled == null) detectors = compiled = compileAll();
        return compiled.get(BiomeDetectorConfig.dimensionDetectors.getOrDefault(dimension, BiomeDetectorConfig.defaultDetector));
    }

    private static Map<String, RuleBasedBiomeDetector> compileAll() {
        Map<String, RuleBasedBiomeDetector> compiled = new HashMap<>();
        BiomeDetectorConfig.detectors.forEach((name, rules) -> compiled.put(name, compile(name, rules)));

        BiomeDetectorConfig.dimensionDetectors.forEach((dim, name) -> {
            if (!compiled.containsKey(name)) Tags.LOGGER.warn("AAAM biome detectors: dimension {} uses unknown detector {}", dim, name);
        });
        if (!BiomeDetectorConfig.defaultDetector.isEmpty() && !compiled.containsKey(BiomeDetectorConfig.defaultDetector))
            Tags.LOGGER.warn("AAAM biome detectors: unknown default detector {}", BiomeDetectorConfig.defaultDetector);
        return compiled;
    }

    private static RuleBasedBiomeDetector compile(String detectorName, List<DetectorRule> configRules) {
        List<RuleBasedBiomeDetector.Rule> rules = new ArrayList<>();
        List<String> countNames = new ArrayList<>();
        List<String> groups = new ArrayList<>();

        for (DetectorRule configRule : configRules) {
            try {
                List<RuleBasedBiomeDetector.Condition> conditions = new ArrayList<>();
                for (DetectorRule.Condition condition : configRule.conditions) {
                    RuleBasedBiomeDetector.Condition compiled = compileCondition(condition);
                    if (compiled != null) conditions.add(compiled);
                }

                int fixedResult = RuleBasedBiomeDetector.COLUMN_BIOME;
                String extTile = null;
                if (configRule.result.contains(":")) {
                    Biome biome = getBiome(configRule.result);
                    if (biome == null) throw new MissingModException();
                    fixedResult = Biome.getIdForBiome(biome);
                }
                else if (!configRule.result.equals("biome")) extTile = configRule.result;

                int group = -1;
                if (!configRule.group.isEmpty()) {
                    group = groups.indexOf(configRule.group);
                    if (group < 0) {
                        group = groups.size();
                        groups.add(configRule.group);
                    }
                }

                int nameIndex = -1;
                if (!configRule.name.isEmpty()) {
                    nameIndex = countNames.indexOf(configRule.name);
                    if (nameIndex < 0) {
                        nameIndex = countNames.size();
                        countNames.add(configRule.name);
                    }
                }

                rules.add(new RuleBasedBiomeDetector.Rule(configRule.weight, group, nameIndex, fixedResult, extTile, conditions));
            } catch (MissingModException e) {
                Tags.LOGGER.debug("AAAM biome detector {}: ignoring rule {} of a mod that isn't loaded", detectorName, configRule.name);
            } catch (IllegalArgumentException e) {
                Tags.LOGGER.warn("AAAM biome detector {}: ignoring rule {}: {}", detectorName, configRule.name, e.getMessage());
            }
        }

        return new RuleBasedBiomeDetector(detectorName, rules, countNames, groups.size());
    }

    /** null if the condition always matches */
    @Nullable
    private static RuleBasedBiomeDetector.Condition compileCondition(DetectorRule.Condition condition) {
        RuleBasedBiomeDetector.Condition compiled;
        switch (condition.type.toUpperCase(Locale.ROOT)) {
            case "BIOME": {
                Set<Biome> biomes = new HashSet<>();
                for (String value : condition.values) addIfPresent(biomes, getBiome(value));
                if (biomes.isEmpty() && !condition.values.isEmpty()) return onlyMissingMods(condition);
                compiled = (chunk, x, z, top, biome, groundLevel) -> biome != null && biomes.contains(biome);
                break;
            }
            case "BIOME_TYPE": {
                Set<Biome> biomes = new HashSet<>();
                for (String value : condition.values) biomes.addAll(BiomeDictionary.getBiomes(getBiomeType(value)));
                compiled = (chunk, x, z, top, biome, groundLevel) -> biome != null && biomes.contains(biome);
                break;
            }
            case "BLOCK": {
                Set<Block> blocks = new HashSet<>();
                for (String value : condition.values) addIfPresent(blocks, getBlock(value));
                if (blocks.isEmpty() && !condition.values.isEmpty()) return onlyMissingMods(condition);
                int y = condition.yRelative;
                switch (condition.yLookupType.toUpperCase(Locale.ROOT)) {
                    case "TOP":
                        compiled = (chunk, x, z, top, biome, groundLevel) -> blocks.contains(chunk.getBlockState(x, top + y, z).getBlock());
                        break;
                    case "ABSOLUTE":
                        compiled = (chunk, x, z, top, biome, groundLevel) -> blocks.contains(chunk.getBlockState(x, y, z).getBlock());
                        break;
                    default:
                        throw new IllegalArgumentException("unknown yLookupType " + condition.yLookupType);
                }
                break;
            }
            case "BELOW_GROUND": {
                int depth = condition.yRelative;
                compiled = (chunk, x, z, top, biome, groundLevel) -> top < groundLevel - depth;
                break;
            }
            default: {
                Function<DetectorRule.Condition, RuleBasedBiomeDetector.Condition> factory = CUSTOM_TYPES.get(condition.type.toUpperCase(Locale.ROOT));
                if (factory == null) throw new IllegalArgumentException("unknown condition type " + condition.type);
                compiled = factory.apply(condition);
            }
        }

        if (!condition.negate) return compiled;
        RuleBasedBiomeDetector.Condition positive = compiled;
        return (chunk, x, z, top, biome, groundLevel) -> !positive.test(chunk, x, z, top, biome, groundLevel);
    }

    /** Rules that can't match without a mod that isn't loaded are skipped, negated conditions of such mods always match */
    @Nullable
    private static RuleBasedBiomeDetector.Condition onlyMissingMods(DetectorRule.Condition condition) {
        if (condition.negate) return null;
        throw new MissingModException();
    }

    private static <T> void addIfPresent(Set<T> set, @Nullable T value) {
        if (value != null) set.add(value);
    }

    /** null if the id belongs to a mod that isn't loaded */
    @Nullable
    private static Biome getBiome(String id) {
        ResourceLocation location = new ResourceLocation(id);
        Biome biome = ForgeRegistries.BIOMES.getValue(location);
        if (biome != null) return biome;
        if (isModMissing(location)) return null;
        throw new IllegalArgumentException("unknown biome " + id);
    }

    private static BiomeDictionary.Type getBiomeType(String name) {
        for (BiomeDictionary.Type type : BiomeDictionary.Type.getAll())
            if (type.getName().equalsIgnoreCase(name)) return type;
        throw new IllegalArgumentException("unknown biome type " + name);
    }

    /** null if the id belongs to a mod that isn't loaded */
    @Nullable
    private static Block getBlock(String id) {
        ResourceLocation location = new ResourceLocation(id);
        if (ForgeRegistries.BLOCKS.containsKey(location)) return ForgeRegistries.BLOCKS.getValue(location);
        if (isModMissing(location)) return null;
        throw new IllegalArgumentException("unknown block " + id);
    }

    private static boolean isModMissing(ResourceLocation location) {
        return !location.getNamespace().equals("minecraft") && !Loader.isModLoaded(location.getNamespace());
    }

    private static class MissingModException extends RuntimeException {}
}
