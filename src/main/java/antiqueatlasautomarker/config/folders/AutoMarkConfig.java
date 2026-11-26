package antiqueatlasautomarker.config.folders;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.ConfigHandler;
import antiqueatlasautomarker.config.data.AutoMarkSetting;
import fermiumbooter.FermiumBooter;
import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class AutoMarkConfig {
    static {
        if(!FermiumBooter.NAME.equals("FermiumBooter"))
            Tags.LOGGER.warn("Running on modified FermiumBooter. This is not recommended and can cause crashes. FermiumBooter is compatible with all known other Mixin providers.");

        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.structuremarkers.json");

        ConfigHandler.enqueueCompatMixin("mixins.aaam.battletowers.json", "battletowers", () -> ConfigHandler.automark.battletowers.enabled);
        ConfigHandler.enqueueCompatMixin("mixins.aaam.doomlikedungeons.json", "dldungeonsjbg", () -> ConfigHandler.automark.doomlike.enabled);
        ConfigHandler.enqueueCompatMixin("mixins.aaam.dungeons2.json", "dungeons2", () -> ConfigHandler.automark.dungeons2.enabled);
        ConfigHandler.enqueueCompatMixin("mixins.aaam.quark.json", "quark", () -> ConfigHandler.automark.quark.enabled);
        ConfigHandler.enqueueCompatMixin("mixins.aaam.bettermineshafts.json", "bettermineshafts", () -> ConfigHandler.automark.bettermineshafts.enabled);
        ConfigHandler.enqueueCompatMixin("mixins.aaam.lycanitesmobs.json", "lycanitesmobs", () -> ConfigHandler.automark.lycanitesmobs.enabled);
    }

    @Config.Comment("OTG Config")
    @Config.Name("Open Terrain Generator")
    public OTGConfig otg = new OTGConfig();

    @Config.Comment("Battletowers Marker Config")
    @Config.Name("Battletowers")
    public AutoMarkSetting.Data battletowers = new AutoMarkSetting.Data("battleTower", true, "antiqueatlas:wizardtower", "DEFAULT");

    @Config.Comment("Settings for marking Gold Wyrms using a hotkey")
    @Config.Name("Defiled Lands Gold Wyrm Key")
    public AutoMarkSetting.Data defiledlands = new AutoMarkSetting.Data(null, false, "antiqueatlas:defiled", "Gold Bookwyrm");

    @Config.Comment("Doomlike Dungeons Marker Config")
    @Config.Name("Doomlike Dungeons")
    public AutoMarkSetting.Data doomlike = new AutoMarkSetting.Data("doomlike", true, "antiqueatlas:dungeon", "DEFAULT");

    @Config.Comment("Dungeons2 Marker Config")
    @Config.Name("Dungeons2")
    public AutoMarkSetting.Data dungeons2 = new AutoMarkSetting.Data("dungeons2", true, "antiqueatlas:dungeon", "DEFAULT");

    @Config.Comment("Roguelike Dungeons Marker Config")
    @Config.Name("Roguelike Dungeons")
    public RoguelikeConfig roguelike = new RoguelikeConfig("roguelike", false, "antiqueatlas:dungeon", "DEFAULT");

    @Config.Comment("Settings for marking Quark Piratship")
    @Config.Name("Quark Pirateship")
    public AutoMarkSetting.Data quark = new AutoMarkSetting.Data("quarkPirateShip", true, "antiqueatlas:skull", "DEFAULT");

    @Config.Comment("Ice And Fire Marker Config")
    @Config.Name("Ice And Fire")
    public IceAndFireConfig iceandfire = new IceAndFireConfig();

    @Config.Comment("Better Mineshafts Marker Config")
    @Config.Name("Better Mineshafts")
    public AutoMarkSetting.Data bettermineshafts = new AutoMarkSetting.Data("betterMineshaft", false, "antiqueatlas:tracks", "DEFAULT");

    @Config.Comment("Lycanites Mobs Marker Config")
    @Config.Name("Lycanites Dungeons")
    public AutoMarkSetting.Data lycanitesmobs = new AutoMarkSetting.Data("lycanite", true, "antiqueatlas:dungeon", "DEFAULT");

    @Config.Comment("Custom Position Markers Config")
    @Config.Name("Custom Positions")
    public CustomPositionConfig customPosition = new CustomPositionConfig();

    @Config.Comment("Ruins Marker Config")
    @Config.Name("Ruins")
    public RuinsConfig ruins = new RuinsConfig();

    @Config.Comment("Waystone Marker Config")
    @Config.Name("Waystones")
    public WaystonesConfig waystones = new WaystonesConfig();

    @Config.Comment({
            "MapGenStructure Marker Config",
            "This gives marker configs for modded and vanilla structures that use the vanilla MapGenStructure system"
    })
    @Config.Name("Vanilla MapGenStructures")
    public MapGenStructuresConfig mapGenStructs = new MapGenStructuresConfig();

    @Config.Comment("Enchantment Marker Config")
    @Config.Name("Enchantments")
    public EnchantmentConfig enchantments = new EnchantmentConfig();

    @Config.Comment("Options for custom marker labels")
    @Config.Name("Lang Keys")
    public LocalisationConfig localisation = new LocalisationConfig();

    @Config.Comment("Options for AARC Addon Compat")
    @Config.Name("AARC Addon")
    public AARCAddonConfig aarcAddon = new AARCAddonConfig();

}
