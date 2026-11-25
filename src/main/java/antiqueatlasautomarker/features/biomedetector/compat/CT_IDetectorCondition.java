package antiqueatlasautomarker.features.biomedetector.compat;

import antiqueatlasautomarker.Tags;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import stanhebben.zenscript.annotations.ZenClass;

@ZenRegister
@ZenDoc("Function of a custom biome detector condition type, tested for every block column of a scanned chunk")
@ZenClass("mods." + Tags.MODID + ".IDetectorCondition")
public interface CT_IDetectorCondition {
    @ZenDoc("Returns whether the column matches. Negate is applied afterwards")
    boolean test(CT_DetectorColumn column, CT_DetectorCfgValues condition);
}
