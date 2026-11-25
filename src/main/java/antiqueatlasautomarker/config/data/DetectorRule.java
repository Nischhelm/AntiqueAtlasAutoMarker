package antiqueatlasautomarker.config.data;

import meldexun.betterconfig.api.Order;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Field documentation is in the comment of BiomeDetectorConfig.detectors to not repeat it for every rule */
public class DetectorRule {
    @Order(0) public String name = "";
    @Order(1) public int weight = 1;
    @Order(2) public String result = "biome";
    @Order(3) public String group = "";
    @Order(4) public List<Condition> conditions = new ArrayList<>();

    public DetectorRule() {}

    public DetectorRule(String name, int weight, String result, String group, Condition... conditions) {
        this.name = name;
        this.weight = weight;
        this.result = result;
        this.group = group;
        this.conditions = new ArrayList<>(Arrays.asList(conditions));
    }

    public static class Condition {
        @Order(0) public String type = "BIOME";
        @Order(1) public boolean negate = false;
        @Order(2) public List<String> values = new ArrayList<>();
        @Order(3) public String yLookupType = "TOP";
        @Order(4) public int yRelative = 0;

        public Condition() {}

        public Condition(String type, boolean negate, String yLookupType, int yRelative, String... values) {
            this.type = type;
            this.negate = negate;
            this.yLookupType = yLookupType;
            this.yRelative = yRelative;
            this.values = new ArrayList<>(Arrays.asList(values));
        }

        public static Condition biome(boolean negate, String... biomes) {
            return new Condition("BIOME", negate, "TOP", 0, biomes);
        }

        public static Condition biomeType(boolean negate, String... types) {
            return new Condition("BIOME_TYPE", negate, "TOP", 0, types);
        }

        public static Condition block(String yLookupType, int yRelative, boolean negate, String... blocks) {
            return new Condition("BLOCK", negate, yLookupType, yRelative, blocks);
        }

        public static Condition belowGround(int depth) {
            return new Condition("BELOW_GROUND", false, "TOP", depth);
        }
    }
}
