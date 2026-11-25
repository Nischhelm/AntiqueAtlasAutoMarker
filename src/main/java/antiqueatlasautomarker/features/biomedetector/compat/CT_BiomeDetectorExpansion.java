package antiqueatlasautomarker.features.biomedetector.compat;

import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.event.IEventHandle;
import crafttweaker.api.event.IEventManager;
import crafttweaker.util.EventList;
import crafttweaker.util.IEventHandler;
import stanhebben.zenscript.annotations.ZenExpansion;
import stanhebben.zenscript.annotations.ZenMethod;

@SuppressWarnings("unused")
@ZenDoc("Adds the AAAM biome detector event to the event manager")
@ZenExpansion("crafttweaker.events.IEventManager")
@ZenRegister
public class CT_BiomeDetectorExpansion {
    private static final EventList<CT_BiomeDetectorEvent> HANDLERS = new EventList<>();

    @ZenDoc("Called after a biome detector chose the tile of a scanned chunk")
    @ZenMethod
    public static IEventHandle onBiomeDetector(IEventManager manager, IEventHandler<CT_BiomeDetectorEvent> handler) {
        return HANDLERS.add(handler);
    }

    public static boolean hasBiomeDetectorHandlers() {
        return HANDLERS.hasHandlers();
    }

    public static void publishBiomeDetector(CT_BiomeDetectorEvent event) {
        HANDLERS.publish(event);
    }

    @ZenDoc("Removes all biome detector event handlers")
    @ZenMethod
    public static void clearBiomeDetectorHandlers(IEventManager manager) {
        HANDLERS.clear();
    }
}
