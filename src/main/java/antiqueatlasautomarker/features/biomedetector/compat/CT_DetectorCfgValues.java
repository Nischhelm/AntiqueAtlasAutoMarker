package antiqueatlasautomarker.features.biomedetector.compat;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.data.DetectorRule;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;

@SuppressWarnings("unused")
@ZenRegister
@ZenDoc("The config values of a custom biome detector condition.")
@ZenClass("mods." + Tags.MODID + ".DetectorCfgValues")
public class CT_DetectorCfgValues {
    private final String type;
    private final String[] values;
    private final String yLookupType;
    private final int yRelative;

    CT_DetectorCfgValues(DetectorRule.Condition config) {
        this.type = config.type;
        this.values = config.values.toArray(new String[0]);
        this.yLookupType = config.yLookupType;
        this.yRelative = config.yRelative;
    }

    @ZenDoc("Condition type as written in the config")
    @ZenMethod
    @ZenGetter("type")
    public String getType() {
        return this.type;
    }

    @ZenDoc("Config values of the condition")
    @ZenMethod
    @ZenGetter("values")
    public String[] getValues() {
        return this.values;
    }

    @ZenDoc("Config yLookupType of the condition, TOP by default")
    @ZenMethod
    @ZenGetter("yLookupType")
    public String getYLookupType() {
        return this.yLookupType;
    }

    @ZenDoc("Config yRelative of the condition, 0 by default")
    @ZenMethod
    @ZenGetter("yRelative")
    public int getYRelative() {
        return this.yRelative;
    }
}
