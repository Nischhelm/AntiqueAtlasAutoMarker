package antiqueatlasautomarker.config.folders;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.config.ConfigHandler;
import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class FixConfig {
    static {
        FermiumRegistryAPI.enqueueMixin("mixins.aaam.antiqueatlas.overhaul.updateside.json", () -> ConfigHandler.fixes.updateSide != UpdateSide.DISABLE_MIXIN);
    }

    @Config.Comment("AA Global Markers are buggy + laggy. Built-in global markers (village + end city) already get rerouted to AAAM structure markers. Keep this enabled to reroute any other modded markers to AAAM structure markers. Disabling this can lead to unexpected behavior.")
    @Config.Name("Reroute modded Global Markers")
    public boolean rerouteGlobalMarkers = true;

    @Config.Comment("Antique Atlas sends packets to all players whenever anything is added to or removed from any atlas (markers/tiles). Set to true to only send packets to players with the modified atlas in inventory.")
    @Config.Name("Only send to all holding the atlas")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson  = "mixins.aaam.antiqueatlas.overhaul.sendtoallholding.json", defaultValue = true)
    public boolean sendToAllHolding = true;

    @Config.Comment("AA doesn't allocate the correct size for some packets which can lead to crashes. This fixes it.")
    @Config.Name("Fix DimensionUpdatePacket Crash")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson  = "mixins.aaam.antiqueatlas.overhaul.bytebufcrashfix.json", defaultValue = true)
    public boolean byteBufCrashFix = true;

    @Config.Comment("Whenever Antique Atlas checks for atlases in a players inventory it forgets to also check the offhand. Set to true to check offhand as well.")
    @Config.Name("Check offhand for atlases")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson  = "mixins.aaam.antiqueatlas.overhaul.offhand.json", defaultValue = true)
    public boolean checkOffhand = true;

    @Config.Comment("Antique Atlas uses a questionable regex to check if a marker label is a lang key (not allowing numbers for example), instead of using I18n.hasKey. It also only allows one parameter for parameterised lang keys. Both get fixed by this.")
    @Config.Name("Fix Atlas Marker Lang Keys")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson  = "mixins.aaam.antiqueatlas.overhaul.langkey.json", defaultValue = true)
    public boolean fixLangKeys = true;

    @Config.Comment("When combining atlases, the stack size of the output slot is not set correctly, resulting in a dupe. This fixes it.")
    @Config.Name("Fix Atlas Combining Recipe Dupe")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson  = "mixins.aaam.antiqueatlas.overhaul.recipedupe.json", defaultValue = true)
    public boolean fixCombiningRecipe = true;

    @Config.Comment("Marker data is sent in one packet per dimension, which can get really large and lag the server. Keep this enabled to send the markers in chunks of 100 markers per packet to reduce lag on player login.")
    @Config.Name("Marker data in smaller packets")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.aaam.antiqueatlas.overhaul.markerpacketchunking.json", defaultValue = true)
    public boolean markerPacketChunking = true; //TODO: chunk it even more

    @Config.Comment({
            "The area around every player is always scanned to check if anything has changed on the atlas or if theres newly explored chunks.",
            "By default this happens both on server and on client and is somewhat computation- and network-heavy.",
            "However, there isn't really a reason to do it on both sides.",
            "Due to a bug in AA, only the Atlas #0 was actually updated for both sides, all other atlases only updated on the clientside",
            "That's why shared atlases that arent #0 would not update the other players explored area except for client relogs",
            "To make shared atlases update the other players tiles, this config is set to SERVER by default.",
            "Setting to CLIENT will only remove networking overhead, as the server will still scan around the player, just not send to client.",
            "Setting to BOTH restores the behavior of old atlas #0, but for all atlases. I can't really see any upsides of doing so (might be minimally smoother)",
            "This fix should also remove rare occurrences of the entries of one atlas bleeding into another of a totally different player",
            "Set to DISABLE_MIXIN to disable this fix on next restart."
    })
    @Config.Name("Atlas Scanning Update Side")
    public UpdateSide updateSide = UpdateSide.SERVER;
    public enum UpdateSide { SERVER, CLIENT, BOTH, DISABLE_MIXIN }

    @Config.Comment({
            "The original Structure Watchers (for adding custom tiles and markers to villages, nether cities, end cities) use some hacks due to not having access to mixins. ",
            "This makes it more straightforward, reducing the performance impact."
    })
    @Config.Name("Fix StructureWatcher Performance")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.aaam.antiqueatlas.overhaul.structurewatchers.json", defaultValue = true)
    public boolean fixStructureWatchers = true;

    @Config.Comment({
            "Antique Atlas stores the ids of custom tiles (villages, nether fortresses, modded structures, ...) globally in tileids.json and overwrites them with the ids of any server you join.",
            "Worlds only save the ids though, so after playing on a server, tiles in a singleplayer world can show up as completely different tiles.",
            "Set to true to save the tile ids per world. Worlds that don't have saved tile ids yet use the ones from tileids.json."
    })
    @Config.Name("Save Tile Ids per World")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.aaam.antiqueatlas.overhaul.tileidsperworld.json", defaultValue = true)
    public boolean tileIdsPerWorld = true;

    @Config.Comment("Tiles with biome ids that don't exist (for example biomes of removed mods) make Antique Atlas log \"Biome is null\" every frame. This fixes it.")
    @Config.Name("Fix Null Biome Log Spam")
    @Config.RequiresMcRestart
    @MixinConfig.MixinToggle(mixinJson = "mixins.aaam.antiqueatlas.overhaul.nullbiome.json", defaultValue = true)
    public boolean fixNullBiomeSpam = true;
}
