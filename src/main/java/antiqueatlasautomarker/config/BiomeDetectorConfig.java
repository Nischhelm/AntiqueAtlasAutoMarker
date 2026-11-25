package antiqueatlasautomarker.config;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.data.DetectorRule;
import meldexun.betterconfig.api.BetterConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static antiqueatlasautomarker.config.data.DetectorRule.Condition.*;

@BetterConfig(
        modid = Tags.MODID,
        name = "aaam_biomedetectors",
        bigCategoryComments = false,
        addDefaultsToComments = false
)
public class BiomeDetectorConfig {
    @Config.Comment({
            "Only used if \"Rule-based Biome Detection\" is enabled in the main AAAM config.",
            "These are named rulesets that decide which tile a chunk gets on the atlas.",
            "Every column (x/z) of a chunk is checked against every rule. A matching rule adds its weight to the bucket of its result.",
            "The bucket with the highest sum wins, ties go to the bucket of the rule that's farther up.",
            "",
            "Rule fields:",
            "  name: count type in BiomeDetectorEvent. Rules with the same name share their count (giving an OR connection)",
            "  weight: added to the result bucket per matching block column",
            "  result: \"biome\" for the biome of the column, a biome id like \"minecraft:river\", or a pseudo tile name like lava, ravine, endIsland, endIslandPlants, endVoid, CAVE_WALLS",
            "  group: if not empty, only the first matching rule of that group counts per column",
            "  conditions: all have to match. Keep empty to always match.",
            "",
            "Condition fields:",
            "  type: BIOME (biome ids), BIOME_TYPE (biome dictionary types), BLOCK (block ids), BELOW_GROUND (top is more than yRelative blocks below the average ground level of the world)",
            "        or a type added with CraftTweaker via mods.antiqueatlasautomarker.BiomeDetectors.addCondition",
            "  negate: inverts the condition",
            "  values: matches if any value matches. Ids of mods that aren't loaded are ignored, rules that can't match without them too",
            "  yLookupType: BLOCK only. ABSOLUTE: yRelative is the height. TOP: yRelative is an offset to the height map top, which is the lowest block above all light blocking blocks",
            "        (yRelative=-1 is the top solid block or water, 0 is above it, which is where lava, plants and air are)",
            "  yRelative: see yLookupType and BELOW_GROUND"
    })
    @Config.Name("Detectors")
    @Order(0) public static Map<String, ArrayList<DetectorRule>> detectors = defaultDetectors();

    @Config.Comment("Which detector is used in which dimension id")
    @Config.Name("Dimension Detectors")
    @Order(1) public static Map<Integer, String> dimensionDetectors = defaultDimensionDetectors();

    @Config.Comment("Detector used in dimensions not listed in Dimension Detectors. Leave empty to use Antique Atlas detection there.")
    @Config.Name("Default Detector")
    @Order(2) public static String defaultDetector = "overworld";

    private static Map<String, ArrayList<DetectorRule>> defaultDetectors() {
        Map<String, ArrayList<DetectorRule>> map = new LinkedHashMap<>();
        map.put("overworld", new ArrayList<>(Arrays.asList(
                new DetectorRule("biome", 4, "biome", "priority", biomeType(false, "WATER")),
                new DetectorRule("biome", 3, "biome", "priority", biomeType(false, "BEACH")),
                new DetectorRule("biome", 1, "biome", "priority"),
                new DetectorRule("water", 2, "minecraft:river", "surface", block("TOP", -1, false, "minecraft:water"), biomeType(true, "SWAMP"), biome(false, "biomesoplenty:marsh")),
                new DetectorRule("water", 3, "minecraft:river", "surface", block("TOP", -1, false, "minecraft:water"), biomeType(true, "SWAMP")),
                new DetectorRule("ravine", 12, "ravine", "", belowGround(7)),
                new DetectorRule("lava", 6, "lava", "surface", block("TOP", 0, false, "minecraft:lava"))
        )));
        map.put("nether", new ArrayList<>(Arrays.asList(
                new DetectorRule("lava", 4, "lava", "", block("ABSOLUTE", 31, false, "minecraft:lava")),
                new DetectorRule("wall", 4, "CAVE_WALLS", "", block("ABSOLUTE", 50, true, "minecraft:air")),
                new DetectorRule("biome", 3, "biome", "")
        )));
        map.put("end", new ArrayList<>(Arrays.asList(
                new DetectorRule("biome", 1, "biome", "", biome(true, "minecraft:sky")),
                new DetectorRule("chorus", 257, "endIslandPlants", "", biome(false, "minecraft:sky"), block("TOP", 0, false, "minecraft:chorus_flower", "minecraft:chorus_plant")),
                new DetectorRule("endstone", 1, "endIsland", "", biome(false, "minecraft:sky")),
                new DetectorRule("void", 2, "BE_ICE_STARFIELD_VOID", "void", block("TOP", -1, false, "minecraft:air"), biome(false, "betterendforge:ice_starfield")),
                new DetectorRule("void", 2, "endVoid", "void", block("TOP", -1, false, "minecraft:air"))
        )));
        return map;
    }

    private static Map<Integer, String> defaultDimensionDetectors() {
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(0, "overworld");
        map.put(-1, "nether");
        map.put(1, "end");
        return map;
    }
}
