package antiqueatlasautomarker.features.biomedetector.rules;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.features.biomedetector.BiomeDetectorEvent;
import hunternif.mc.atlas.core.BiomeDetectorBase;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import hunternif.mc.atlas.util.ByteUtil;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;

import javax.annotation.Nullable;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RuleBasedBiomeDetector extends BiomeDetectorBase {
    static final int COLUMN_BIOME = Integer.MIN_VALUE;

    private final String name;
    private final List<Rule> rules;
    private final List<String> countNames;
    private final int groupCount;
    private final Set<String> warnedTiles = ConcurrentHashMap.newKeySet();

    RuleBasedBiomeDetector(String name, List<Rule> rules, List<String> countNames, int groupCount) {
        this.name = name;
        this.rules = rules;
        this.countNames = countNames;
        this.groupCount = groupCount;
    }

    @Override
    public int getBiomeID(Chunk chunk) {
        int[] chunkBiomes;
        try {
            chunkBiomes = ByteUtil.unsignedByteToIntArray(biomeArrayMethod.invoke(chunk));
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }

        int[] results = new int[this.rules.size()];
        for (int i = 0; i < results.length; i++)
            results[i] = this.resolveResult(this.rules.get(i));

        int groundLevel = chunk.getWorld().provider.getAverageGroundLevel();
        Map<Integer, Bucket> buckets = new HashMap<>();
        List<Map<Integer, Integer>> namedCounts = new ArrayList<>();
        for (int i = 0; i < this.countNames.size(); i++) namedCounts.add(new HashMap<>());
        boolean[] groupUsed = new boolean[this.groupCount];

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int biomeId = chunkBiomes[x << 4 | z];
                Biome biome = biomeId >= 0 ? Biome.getBiomeForId(biomeId) : null;
                int top = chunk.getHeightValue(x, z);
                Arrays.fill(groupUsed, false);

                for (int i = 0; i < results.length; i++) {
                    Rule rule = this.rules.get(i);
                    if (rule.group >= 0 && groupUsed[rule.group]) continue;
                    if (!rule.matches(chunk, x, z, top, biome, groundLevel)) continue;
                    if (rule.group >= 0) groupUsed[rule.group] = true;

                    int result = results[i] == COLUMN_BIOME ? (biome != null ? biomeId : ExtTileIdMap.NOT_FOUND) : results[i];
                    if (result == ExtTileIdMap.NOT_FOUND) continue;

                    Bucket bucket = buckets.get(result);
                    if (bucket == null) buckets.put(result, bucket = new Bucket(i));
                    bucket.count += rule.weight;
                    if (rule.nameIndex >= 0) namedCounts.get(rule.nameIndex).merge(result, rule.weight, Integer::sum);
                }
            }
        }

        int chosenId = ExtTileIdMap.NOT_FOUND;
        Bucket chosen = null;
        for (Map.Entry<Integer, Bucket> entry : buckets.entrySet()) {
            Bucket bucket = entry.getValue();
            if (chosen == null || bucket.count > chosen.count || bucket.count == chosen.count && bucket.firstRule < chosen.firstRule) {
                chosen = bucket;
                chosenId = entry.getKey();
            }
        }

        BiomeDetectorEvent event = new BiomeDetectorEvent(chunk, chosenId);
        for (int i = 0; i < this.countNames.size(); i++) {
            Map.Entry<Integer, Integer> max = null;
            for (Map.Entry<Integer, Integer> entry : namedCounts.get(i).entrySet())
                if (max == null || entry.getValue() > max.getValue()) max = entry;
            if (max != null) event.setCountAndIdFor(this.countNames.get(i), max.getKey(), max.getValue());
            else {
                int id = this.defaultIdFor(i, results);
                if (id != ExtTileIdMap.NOT_FOUND) event.setCountAndIdFor(this.countNames.get(i), id, 0);
            }
        }
        MinecraftForge.EVENT_BUS.post(event);
        return event.getChosenBiomeId();
    }

    /** Result of the first rule with that name that doesn't depend on the column, so scripts can still choose a name that matched nowhere */
    private int defaultIdFor(int nameIndex, int[] results) {
        for (int i = 0; i < results.length; i++)
            if (this.rules.get(i).nameIndex == nameIndex && results[i] != COLUMN_BIOME && results[i] != ExtTileIdMap.NOT_FOUND)
                return results[i];
        return ExtTileIdMap.NOT_FOUND;
    }

    /** Ext tile ids are looked up on every scan since they can change between worlds */
    private int resolveResult(Rule rule) {
        if (rule.extTile == null) return rule.fixedResult;
        int id = ExtTileIdMap.instance().getPseudoBiomeID(rule.extTile);
        if (id == ExtTileIdMap.NOT_FOUND && this.warnedTiles.add(rule.extTile))
            Tags.LOGGER.warn("AAAM biome detector {}: no tile named {}, ignoring rules using it", this.name, rule.extTile);
        return id;
    }

    private static class Bucket {
        final int firstRule;
        int count = 0;

        Bucket(int firstRule) {
            this.firstRule = firstRule;
        }
    }

    static class Rule {
        final int weight;
        final int group;
        final int nameIndex;
        /** biome id or COLUMN_BIOME, only used if extTile is null */
        final int fixedResult;
        @Nullable final String extTile;
        final List<Condition> conditions;

        Rule(int weight, int group, int nameIndex, int fixedResult, @Nullable String extTile, List<Condition> conditions) {
            this.weight = weight;
            this.group = group;
            this.nameIndex = nameIndex;
            this.fixedResult = fixedResult;
            this.extTile = extTile;
            this.conditions = conditions;
        }

        boolean matches(Chunk chunk, int x, int z, int top, @Nullable Biome biome, int groundLevel) {
            for (Condition condition : this.conditions)
                if (!condition.test(chunk, x, z, top, biome, groundLevel)) return false;
            return true;
        }
    }

    @FunctionalInterface
    public interface Condition {
        boolean test(Chunk chunk, int x, int z, int top, @Nullable Biome biome, int groundLevel);
    }
}
