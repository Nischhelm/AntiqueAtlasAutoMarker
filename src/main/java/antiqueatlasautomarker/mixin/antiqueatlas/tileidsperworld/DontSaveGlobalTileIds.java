package antiqueatlasautomarker.mixin.antiqueatlas.tileidsperworld;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import hunternif.mc.atlas.CommonProxy;
import net.minecraftforge.event.world.WorldEvent;
import org.spongepowered.asm.mixin.Mixin;

/**
 * tileids.json stays as the startup defaults for worlds that don't have their own tile ids yet.
 * Saving it on world save would write the ids of the current world (or server) into it.
 */
@Mixin(CommonProxy.class)
public abstract class DontSaveGlobalTileIds {
    @WrapMethod(method = "onWorldSave", remap = false)
    private void aaam_dontSaveGlobalTileIds(WorldEvent.Save event, Operation<Void> original) {
    }
}
