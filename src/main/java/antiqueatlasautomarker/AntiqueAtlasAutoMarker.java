package antiqueatlasautomarker;

import antiqueatlasautomarker.command.AAAMCommand;
import antiqueatlasautomarker.compat.ModCompat;
import antiqueatlasautomarker.features.biomedetector.compat.CT_BiomeDetectorEvent;
import antiqueatlasautomarker.features.biomedetector.rules.BiomeDetectorRules;
import antiqueatlasautomarker.config.ConfigHandler;
import antiqueatlasautomarker.config.folders.TileConfig;
import antiqueatlasautomarker.features.custombiometiles.*;
import antiqueatlasautomarker.features.displayotherplayers.OtherPlayersDataHandler;
import antiqueatlasautomarker.handlers.PlayerLogoutHandler;
import antiqueatlasautomarker.features.structuremarkers.compat.RuinsHandler;
import antiqueatlasautomarker.features.tileidsperworld.TileIdsWorldData;
import antiqueatlasautomarker.proxy.CommonProxy;
import fermiumbooter.FermiumBooter;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(
        modid = Tags.MODID,
        version = Tags.VERSION,
        name = Tags.NAME,
        dependencies =
                "required-after:fermiumbooter@[1.6.4,);" +
                "required-after:antiqueatlas;" +
                "required:betterconfig@[1.3.0,)",
        acceptableRemoteVersions = "*"
)
public class AntiqueAtlasAutoMarker {
    public static boolean configWasChangedInternally = false; // true -> save to file on postInit

    @SidedProxy(clientSide = "antiqueatlasautomarker.proxy.ClientProxy", serverSide = "antiqueatlasautomarker.proxy.CommonProxy")
    public static CommonProxy PROXY;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if(event.getSide() == Side.CLIENT) {
            BiomeTileRegistration.registerMissingDefaultTextureSets();
            TileConfig.init();
            MinecraftForge.EVENT_BUS.register(BiomeTileRegistration.class);
        }
        ConfigHandler.registerMapAutoMarkSettings();

        if(ConfigHandler.fixes.sendToAllHolding) MinecraftForge.EVENT_BUS.register(PlayerLogoutHandler.class);
        if(Loader.isModLoaded("ruins")) MinecraftForge.EVENT_BUS.register(RuinsHandler.class);
        if(Loader.isModLoaded("crafttweaker")) MinecraftForge.EVENT_BUS.register(CT_BiomeDetectorEvent.CT_EventForwarder.class);
        if(ConfigHandler.fixes.tileIdsPerWorld) MinecraftForge.EVENT_BUS.register(TileIdsWorldData.class);
        PROXY.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event){
        if(ConfigHandler.tweaks.showOtherPlayers && event.getSide() == Side.CLIENT) MinecraftForge.EVENT_BUS.register(OtherPlayersDataHandler.class);
        PROXY.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ConfigHandler.automark.mapGenStructs.initMapGenStructureMarkersFromRegistry();

        if(event.getSide() == Side.CLIENT) {
            BiomeTileRegistration.registerBiomeTiles(); //normally already done during the biome registry event
            if (ConfigHandler.tiles.useCustomMarkers) CustomMarkers.registerMarkers();
            //These use Nether API lookups, so they stay in postInit
            if (ConfigHandler.tiles.useColorisedBetterEndTiles && ModCompat.betterEnd.isLoaded() && Loader.isModLoaded("nether_api")) BetterEndCompat.registerTiles();
            if (ConfigHandler.tiles.useColorisedBetterNetherTiles && Loader.isModLoaded("betternether") && Loader.isModLoaded("nether_api")) BetterNetherCompat.registerTiles();
        }

        if(configWasChangedInternally) BetterConfigManager.sync(Tags.MODID);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        if(ConfigHandler.fixes.tileIdsPerWorld) TileIdsWorldData.snapshotDefaults();
    }

    @Mod.EventHandler
    public void serverInit(FMLServerStartingEvent event) {
        event.registerServerCommand(new AAAMCommand());
        BiomeDetectorRules.invalidate(); //biomes can differ per world (OTG)
    }
}