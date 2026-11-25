package antiqueatlasautomarker.features.tileidsperworld;

import antiqueatlasautomarker.mixin.antiqueatlas.tileidsperworld.ExtTileIdMapAccessor;
import com.google.common.collect.BiMap;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores the ExtTileIdMap (pseudo biome name -> id) per world instead of only in the global tileids.json.
 * The global map is otherwise shared between all worlds and servers the game connects to, so ids saved in one world could resolve to tiles of another.
 * Worlds without saved ids start from the ids known at load complete (tileids.json + registrations during startup).
 */
public class TileIdsWorldData extends WorldSavedData {
    private static final String DATA_KEY = "aaamTileIds";
    private static Map<String, Integer> defaultIds = null;
    private static TileIdsWorldData current = null;

    private final Map<String, Integer> savedIds = new HashMap<>();

    public TileIdsWorldData(String name) {
        super(name);
    }

    public static void snapshotDefaults() {
        defaultIds = new HashMap<>(getLiveMap());
    }

    public static void onNewIdCreated() {
        if (current != null) current.markDirty();
    }

    private static BiMap<String, Integer> getLiveMap() {
        return ((ExtTileIdMapAccessor) ExtTileIdMap.instance()).getNameToIdMap();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onWorldLoad(WorldEvent.Load event) {
        World world = event.getWorld();
        if (world.isRemote || world.provider.getDimension() != 0) return;

        TileIdsWorldData data = (TileIdsWorldData) world.loadData(TileIdsWorldData.class, DATA_KEY);
        if (data == null) {
            data = new TileIdsWorldData(DATA_KEY);
            world.setData(DATA_KEY, data);
        }
        current = data;
        data.applyToLiveMap();
        data.markDirty();
    }

    private void applyToLiveMap() {
        if (defaultIds == null) snapshotDefaults();

        BiMap<String, Integer> live = getLiveMap();
        live.clear();
        ((ExtTileIdMapAccessor) ExtTileIdMap.instance()).setLastID(-1);

        (this.savedIds.isEmpty() ? defaultIds : this.savedIds).forEach(live::forcePut);

        //names known at startup that this world doesn't have yet
        defaultIds.forEach((name, id) -> {
            if (live.containsKey(name)) return;
            if (!live.containsValue(id)) live.put(name, id);
            else ExtTileIdMap.instance().getOrCreatePseudoBiomeID(name);
        });

        this.savedIds.clear();
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        this.savedIds.clear();
        for (String name : compound.getKeySet())
            this.savedIds.put(name, compound.getInteger(name));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        getLiveMap().forEach(compound::setInteger);
        return compound;
    }
}
