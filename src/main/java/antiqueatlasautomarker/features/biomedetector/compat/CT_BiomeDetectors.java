package antiqueatlasautomarker.features.biomedetector.compat;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.features.biomedetector.rules.BiomeDetectorRules;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings("unused")
@ZenRegister
@ZenDoc("Adds custom condition types to the biome detector rules of aaam_biomedetectors.cfg")
@ZenClass("mods." + Tags.MODID + ".BiomeDetectors")
public class CT_BiomeDetectors {
    private static final Map<String, Holder> CONDITIONS = new HashMap<>();

    @ZenDoc("Adds a condition type usable in the detector rules of aaam_biomedetectors.cfg. Type names are case insensitive and can't be built in ones. Adding a type again replaces its function")
    @ZenMethod
    public static void addCondition(String type, CT_IDetectorCondition condition) {
        String key = type.toUpperCase(Locale.ROOT);
        if (BiomeDetectorRules.isBuiltInType(key)) {
            CraftTweakerAPI.logError("AAAM BiomeDetectors: condition type " + type + " is built in, can't replace it");
            return;
        }

        //Compiled rules keep the holder, so re-adding a type on script reload replaces the function
        Holder holder = CONDITIONS.get(key);
        if (holder != null) {
            holder.function = condition;
            return;
        }
        Holder newHolder = new Holder(condition);
        CONDITIONS.put(key, newHolder);
        BiomeDetectorRules.registerConditionType(key, config -> {
            CT_DetectorCfgValues params = new CT_DetectorCfgValues(config);
            CT_DetectorColumn column = new CT_DetectorColumn();
            return (chunk, x, z, top, biome, groundLevel) -> newHolder.function.test(column.set(chunk, x, z, top, biome, groundLevel), params);
        });
    }

    private static class Holder {
        CT_IDetectorCondition function;

        Holder(CT_IDetectorCondition function) {
            this.function = function;
        }
    }
}
