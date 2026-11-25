package antiqueatlasautomarker.mixin.antiqueatlas.variousfixes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import hunternif.mc.atlas.client.BiomeTextureMap;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BiomeTextureMap.class)
public abstract class NullBiomeFix {
    @WrapMethod(method = "checkRegistration(Lnet/minecraft/world/biome/Biome;)V", remap = false)
    private void aaam_skipNullBiome(Biome biome, Operation<Void> original) {
        if (biome != null) original.call(biome);
    }
}
