package antiqueatlasautomarker.mixin.antiqueatlas.biometiles.biomedetector;

import antiqueatlasautomarker.features.biomedetector.rules.BiomeDetectorRules;
import antiqueatlasautomarker.features.biomedetector.rules.RuleBasedBiomeDetector;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import hunternif.mc.atlas.core.AtlasData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AtlasData.class)
public abstract class UseRuleBasedBiomeDetectors {
    /** Object instead of the package-private IBiomeDetector, the caller casts it */
    @ModifyExpressionValue(
            method = "getBiomeDetectorForDimension",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false),
            remap = false
    )
    private Object aaam_useRuleBasedDetector(Object original, @Local(argsOnly = true) int dimension) {
        RuleBasedBiomeDetector detector = BiomeDetectorRules.getForDimension(dimension);
        return detector != null ? detector : original;
    }
}
