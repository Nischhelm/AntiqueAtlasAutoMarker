package antiqueatlasautomarker.mixin.antiqueatlas.tileidsperworld;

import com.google.common.collect.BiMap;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExtTileIdMap.class)
public interface ExtTileIdMapAccessor {
    @Accessor(value = "nameToIdMap", remap = false)
    BiMap<String, Integer> getNameToIdMap();

    @Accessor(value = "lastID", remap = false)
    void setLastID(int lastID);
}
