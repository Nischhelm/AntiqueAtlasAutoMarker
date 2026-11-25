package antiqueatlasautomarker.features.custombiometiles;

import antiqueatlasautomarker.config.ConfigHandler;
import hunternif.mc.atlas.AntiqueAtlasMod;
import hunternif.mc.atlas.api.AtlasAPI;
import hunternif.mc.atlas.api.TileAPI;
import hunternif.mc.atlas.client.TextureSet;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;

public class NetherTiles {
    public static TextureSet HELL_TEXTURE;

    public static void registerTiles(){
        TileAPI api = AtlasAPI.getTileAPI();

        HELL_TEXTURE = new TextureSet("CUSTOM_HELL", tileLoc("hell")); //Normal nether

        registerCustomTexture(api, TextureSet.CAVE_WALLS);
        BiomeTileRegistration.setBiomeTexture(api, Biomes.HELL, HELL_TEXTURE);

        if(ConfigHandler.tiles.netherTilesWithShore) {
            TextureSet.LAVA.stitchTo(HELL_TEXTURE);
            HELL_TEXTURE.stitchTo(TextureSet.CAVE_WALLS);
        }
    }

    public static int getWallId(){
        return ExtTileIdMap.instance().getPseudoBiomeID(TextureSet.CAVE_WALLS.name);
    }

    private static void registerCustomTexture(TileAPI api, TextureSet set){
        api.registerTextureSet(set);
        api.setCustomTileTexture(set.name, set);
        ExtTileIdMap.instance().getOrCreatePseudoBiomeID(set.name);
    }

    private static ResourceLocation[] tileLoc(String tileName){
        if(ConfigHandler.tiles.netherTilesWithShore) return new ResourceLocation[]{
            new ResourceLocation(AntiqueAtlasMod.ID, "textures/gui/tiles/artsy/"+tileName+"_shore.png"),
            new ResourceLocation(AntiqueAtlasMod.ID, "textures/gui/tiles/artsy/"+tileName+"_shore2.png")
        };
        return new ResourceLocation[]{
                new ResourceLocation(AntiqueAtlasMod.ID, "textures/gui/tiles/artsy/"+tileName+".png")
        };
    }
}
