package antiqueatlasautomarker.features.structuremarkers.compat;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.api.StructureMarkersAPI;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

@SuppressWarnings("unused")
@ZenRegister
@ZenDoc("Adds structure markers from scripts")
@ZenClass(Tags.MODID+".StructureMarker")
public class CraftTweakerCompat {
    @ZenDoc("Puts a structure marker at x/z in the given dimension id into the structure marker list for players to discover. Marker types are in config/antiqueatlas/markers.json, the label shows when hovering over the marker. Example: StructureMarker.markStructure(0, 100, 200, \"diamond\", \"Some Structure\")")
    @ZenMethod
    public static void markStructure(int dimension, int x, int z, String markerType, String markerLabel) {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) return;
        World world = DimensionManager.getWorld(dimension);
        if (world == null) {
            CraftTweakerAPI.logWarning("World for dimension " + dimension + " is not loaded.");
            return;
        }
        StructureMarkersAPI.markStructure(world, x,z, markerType, markerLabel, "");
    }
}
