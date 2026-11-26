package antiqueatlasautomarker.config.folders;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.ConfigHandler;
import antiqueatlasautomarker.config.data.CustomVillageTiles;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import hunternif.mc.atlas.client.BiomeTextureMap;
import hunternif.mc.atlas.client.TextureSet;
import hunternif.mc.atlas.client.TextureSetMap;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.config.Config;

import java.util.*;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class TileConfig {
    static {
        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.tiles.colorisedvanillatiles.json", () -> ConfigHandler.tiles.useColorisedVanillaTiles != EnumTextureSetArtist.NONE);
        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.tiles.customvillagetiles.json", () -> !ConfigHandler.tiles.customVillageTiles.isEmpty());
        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.tiles.autobiomerules.json", () -> !ConfigHandler.tiles.automaticTypeRules.isEmpty());
        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.tiles.stitchtonull.json", () -> !ConfigHandler.tiles.stitchToNullSets.isEmpty());
    }

    @Config.Comment("If a biome doesn't have BiomeTextureSets registered, its biome dictionary types will be used to assign it a textureset. \n" +
            "The rules provided here are matched against the given types in order. The first rule that matches will be used." +
            "This order means that rules with more rare sets of biometypes need to be defined farther up, it gets more generic farther down.\n" +
            "Pattern: type1, type2, type3 = textureset\n" +
            "Where \"|\" denotes \"OR\" and \",\" is used as \"AND\".\n" +
            "Available biomedict types: HOT, COLD, SPARSE, DENSE, WET, DRY, SAVANNA, CONIFEROUS, JUNGLE, SPOOKY, DEAD, LUSH, NETHER, END, MUSHROOM, MAGICAL, RARE, OCEAN, RIVER, WATER, MESA, FOREST, PLAINS, MOUNTAIN, HILLS, SWAMP, SANDY, SNOWY, WASTELAND, BEACH, VOID\n" +
            "Available biome texturesets: ICE, SHORE, ROCK_SHORE, DESERT, PLAINS, SUNFLOWERS, HILLS, DESERT_HILLS, ICE_SPIKES, SNOW_PINES, SNOW_PINES_HILLS, SNOW_HILLS, SNOW, MOUNTAINS_NAKED, MOUNTAINS, MOUNTAINS_SNOW_CAPS, MOUNTAINS_ALL, FOREST, FOREST_HILLS, FOREST_FLOWERS, DENSE_FOREST, DENSE_FOREST_HILLS, BIRCH, BIRCH_HILLS, TALL_BIRCH, TALL_BIRCH_HILLS, DENSE_BIRCH, JUNGLE, JUNGLE_HILLS, JUNGLE_CLIFFS, JUNGLE_EDGE, JUNGLE_EDGE_HILLS, PINES, PINES_HILLS, SAVANNA, SAVANNA_CLIFFS, PLATEAU_SAVANNA_M, MESA, BRYCE, PLATEAU_MESA, PLATEAU_MESA_LOW, PLATEAU_MESA_TREES, PLATEAU_MESA_TREES_LOW, PLATEAU_SAVANNA, MEGA_SPRUCE, MEGA_SPRUCE_HILLS, MEGA_TAIGA, MEGA_TAIGA_HILLS, SWAMP, SWAMP_HILLS, MUSHROOM, WATER, LAVA, LAVA_SHORE, CAVE_WALLS, RAVINE, END_ISLAND, END_ISLAND_PLANTS, END_VOID\n" +
            "NOTE: by default, this is using the same rules that Antique Atlas is using.")
    @Config.Name("Automatic Biometype Rules")
    @Config.RequiresMcRestart
    public List<String> automaticTypeRules = new ArrayList<>(Arrays.asList(
            "SWAMP, HILLS = SWAMP_HILLS",
            "SWAMP = SWAMP",
            "WATER|RIVER, FOREST|JUNGLE, HILLS = SWAMP_HILLS",
            "WATER|RIVER, FOREST|JUNGLE = SWAMP",
            "WATER|RIVER, SNOWY = ICE",
            "WATER|RIVER = WATER",
            "BEACH, MOUNTAIN = ROCK_SHORE",
            "BEACH = SHORE",
            "JUNGLE, MOUNTAIN = JUNGLE_CLIFFS",
            "JUNGLE, HILLS = JUNGLE_HILLS",
            "JUNGLE = JUNGLE",
            "SAVANNA, MOUNTAIN|HILLS = SAVANNA_CLIFFS",
            "SAVANNA = SAVANNA",
            "CONIFEROUS, MOUNTAIN|HILLS = PINES_HILLS",
            "CONIFEROUS = PINES",
            "MESA, FOREST = PLATEAU_MESA_TREES",
            "MESA = PLATEAU_MESA",
            "FOREST, SNOWY, HILLS = SNOW_PINES_HILLS",
            "FOREST, SNOWY = SNOW_PINES",
            "FOREST, SPARSE, HILLS = SPARSE_FOREST_HILLS",
            "FOREST, SPARSE = SPARSE_FOREST",
            "FOREST, DENSE, HILLS = DENSE_FOREST_HILLS",
            "FOREST, DENSE = DENSE_FOREST",
            "FOREST, HILLS = FOREST_HILLS",
            "FOREST = FOREST",
            "PLAINS|WASTELAND, SNOWY|COLD, MOUNTAIN = MOUNTAINS_SNOW_CAPS",
            "PLAINS|WASTELAND, SNOWY|COLD, HILLS = SNOW_HILLS",
            "PLAINS|WASTELAND, SNOWY|COLD = SNOW",
            "PLAINS|WASTELAND, HOT, MOUNTAIN|HILLS = DESERT_HILLS",
            "PLAINS|WASTELAND, HOT = DESERT",
            "PLAINS|WASTELAND, MOUNTAIN|HILLS = HILLS",
            "PLAINS|WASTELAND = PLAINS",
            "MOUNTAIN = MOUNTAINS_NAKED",
            "HILLS, SNOWY|COLD = SNOW_HILLS",
            "HILLS, SANDY = DESERT_HILLS",
            "HILLS = HILLS"
    ));

    @Config.Comment("Define custom village tiles for custom village components here. \n" +
            "Pattern: componentName, textureSetName, priority\n" +
            "Component Names can be found in saves/yourworld/data/Village.dat in entries called \"id\"\n" +
            "This also allows Recurrent Complex village components, use their \"RcSId\"\n" +
            "Waystone Id is \"waystones:village_waystone\"," +
            "Mixin will get disabled on next start if list is empty.")
    @Config.Name("Custom Village Tiles")
    @Config.RequiresMcRestart
    public List<CustomVillageTiles> customVillageTiles = new ArrayList<>();

    @Config.Comment("Will only apply if BetterEnd Backport and NetherAPI are present. By Artsy (2025), slightly modified by Nischhelm.")
    @Config.Name("Use Colorised BetterEnd Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedBetterEndTiles = true;

    @Config.Comment("Will only apply if BetterNether and NetherAPI are present. Made by Artsy.")
    @Config.Name("Use Colorised BetterNether Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedBetterNetherTiles = true;

    @Config.Comment({
            "Add Lava Shore layer above overridden Nether land tile and the less vegetated half of the BetterNether tiles. ",
            "Achieves a similar smooth shore effect as vanilla Antique Atlas nether system (lava, lava_shore, cave_wall)."
    })
    @Config.Name("Nether Tiles use Lava Shore")
    @Config.RequiresMcRestart
    public boolean netherTilesWithShore = true;

//    @Config.Comment("Will only apply if DregoraRL and OTG are present. Not made yet.")
//    @Config.Name("Use Colorised Dregora Tiles")
//    @Config.RequiresMcRestart
    @Config.Ignore
    public boolean useColorisedDregoraTiles = true;

    @Config.Comment("Will only apply if DefiledLands is present. By Artsy (2021), modified original tiles by AA.")
    @Config.Name("Use Colorised DefiledLands Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedDefiledLandsTiles = true;

    @Config.Comment("Will only apply if Traverse is present. By Artsy (2021), modified original tiles by AA.")
    @Config.Name("Use Colorised Traverse Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedTraverseTiles = true;

    @Config.Comment("Will only apply if Biomes'O'Plenty is present. Mostly by Golrith (2015), currently being edited by Nischhelm.")
    @Config.Name("Use Colorised BOP Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedBOPTiles = true;

    @Config.Comment("Will only apply if Thaumcraft is present. By Golrith (2015).")
    @Config.Name("Use Colorised Thaumcraft Tiles")
    @Config.RequiresMcRestart
    public boolean useColorisedThaumcraftTiles = true;

    @Config.Comment("Replaces some AA markers and adds a few more. By Artsy (2021) and Knight Gallade (2025).")
    @Config.Name("Use Custom Markers")
    @Config.RequiresMcRestart
    public boolean useCustomMarkers = true;

    @Config.Comment({
            "List of additional/replaced Markers to use if \"Use Custom Markers\" is enabled. Remove from here to disable individually. By Artsy (2021) and Knight Gallade (2025).",
            "Note: Disabling markers leaves their registration enabled, since that is handled automatically in AntiqueAtlas markers.json config. Delete or modify that file to unregister."
    })
    @Config.Name("Used Custom Markers")
    @Config.RequiresMcRestart
    public Set<String> usedCustomMarkers = new LinkedHashSet<>(Arrays.asList(
            "anvil", "bed", "book", "cave", "defiled", "diamond",
            "dragon_blue", "dragon_gold", "dragon_green", "dragon_red", "dungeon",
            "end_city", "end_city_far", "end_city_mipped_16", "end_city_mipped_32", "farm",
            "nether_portal", "pickaxe", "ruins", "ship", "sword",
            "tower", "tracks", "waystone", "wizardtower",
            "dragon_purple", "lycanites", "megatower",
            "monsterspawner", "parasite", "quadtower"
    ));

    @Config.Comment("Will apply colorised vanilla tiles by either Artsy, Golrith or both, where Golrith is prioritised as that set has missing tiles for various biomes for which Artsy textures are used. By Golrith (2015) and Artsy (2021).")
    @Config.Name("Use Colorised Vanilla Tiles")
    @Config.RequiresMcRestart
    public EnumTextureSetArtist useColorisedVanillaTiles = EnumTextureSetArtist.ARTSY;
    public enum EnumTextureSetArtist{ ARTSY, GOLRITH, BOTH, NONE}

    @Config.Comment("Will modify end void to display as slightly purple. Requires \"Rule-based Biome Detection\"")
    @Config.Name("Purple End Void")
    @Config.RequiresMcRestart
    public boolean purpleVoid = true;

    @Config.Comment({
            "Replaces the Antique Atlas biome detectors with configurable rulesets per dimension, defined in config/aaam_biomedetectors.cfg",
            "The default rulesets also check for biomes in Nether and End, for example when using NetherAPI.",
            "This also propagates BiomeDetectorEvent (has CraftTweaker impl.), with the rule names as count types"
    })
    @Config.Name("Rule-based Biome Detection")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.aaam.antiqueatlas.tiles.biomedetectorrules.json", defaultValue = true)
    public boolean ruleBasedBiomeDetection = true;

    @Config.Comment("Stitching to null (undiscovered chunks) was meant to exist in Antique Atlas but never correctly implemented. AAAM fixes it. \n" +
            "Add texture set names here to make them stitch to null.\n" +
            "By default, AA meant to have ROCK_SHORE and LAVA_SHORE stitch to null.")
    @Config.Name("TextureSets stitch to null")
    @Config.RequiresMcRestart
    public Set<String> stitchToNullSets = new LinkedHashSet<>(Arrays.asList(
            "END_VOID",
            "LAVA_SHORE",
            "LAVA"
    ));

    public static void init() {
        for (String configLine : ConfigHandler.tiles.automaticTypeRules)
            new TextureSetRule(configLine);
    }
    private static final List<TextureSetRule> allRules = new ArrayList<>();
    public static TextureSet getTextureSet(Set<BiomeDictionary.Type> types){
        for(TextureSetRule rule : allRules)
            if(rule.matcher.apply(types)) return rule.textureSet;
        return BiomeTextureMap.defaultTexture; //no match
    }

    public static class TextureSetRule{
        private final Predicate<Set<BiomeDictionary.Type>> matcher;
        private final TextureSet textureSet;

        public TextureSetRule(String configLine){
            if(!configLine.matches("^[\\w,|\\s_]+\\s*=\\s*[\\w_]+$")){
                matcher = types -> false;
                textureSet = BiomeTextureMap.defaultTexture;
                Tags.LOGGER.warn("AAAM: Automatic TextureSet rule doesn't match expected pattern, ignoring {}", configLine);
            } else {
                String[] split = configLine.split("=");
                textureSet = TextureSetMap.instance().getByName(split[1].trim());

                //type1|type2|type3, type4, type5 etc
                configLine = split[0].trim();
                split = configLine.split(",");
                Predicate<Set<BiomeDictionary.Type>> hasToMatchAllGivenTypes = types -> true;
                for(String entry : split){
                    if(entry.contains("|")) {
                        String[] split2 = entry.split("\\|");
                        Predicate<Set<BiomeDictionary.Type>> matchesMultipleTypes = types -> false;
                        for (String inner : split2) {
                            BiomeDictionary.Type typeToCheckFor = BiomeDictionary.Type.getType(inner.trim());
                            matchesMultipleTypes = Predicates.or(matchesMultipleTypes, types -> types.contains(typeToCheckFor));
                        }
                        hasToMatchAllGivenTypes = Predicates.and(hasToMatchAllGivenTypes, matchesMultipleTypes);
                    } else {
                        BiomeDictionary.Type typeToCheckFor = BiomeDictionary.Type.getType(entry.trim());
                        hasToMatchAllGivenTypes = Predicates.and(hasToMatchAllGivenTypes, types -> types.contains(typeToCheckFor));
                    }
                }
                matcher = hasToMatchAllGivenTypes;

                allRules.add(this);
            }
        }
    }
}
