package antiqueatlasautomarker.mixin.antiqueatlas.tileidsperworld;

import antiqueatlasautomarker.features.tileidsperworld.TileIdsWorldData;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExtTileIdMap.class)
public abstract class ExtTileIdMapMixin {
    @Inject(
            method = "getOrCreatePseudoBiomeID",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/BiMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
            remap = false
    )
    private void aaam_markWorldTileIdsDirty(String uniqueName, CallbackInfoReturnable<Integer> cir) {
        TileIdsWorldData.onNewIdCreated();
    }
}
