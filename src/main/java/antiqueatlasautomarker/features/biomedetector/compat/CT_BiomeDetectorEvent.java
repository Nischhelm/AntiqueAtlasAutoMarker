package antiqueatlasautomarker.features.biomedetector.compat;

import antiqueatlasautomarker.Tags;
import antiqueatlasautomarker.features.biomedetector.BiomeDetectorEvent;
import crafttweaker.CraftTweakerAPI;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.block.IBlock;
import crafttweaker.api.event.IWorldEvent;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.world.IBiome;
import crafttweaker.api.world.IWorld;
import crafttweaker.mc1120.world.MCBiome;
import hunternif.mc.atlas.ext.ExtTileIdMap;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;
import stanhebben.zenscript.annotations.ZenSetter;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unused")
@ZenRegister
@ZenDoc("Fired after a biome detector chose the tile of a scanned chunk. Change the chosen tile here")
@ZenClass("mods." + Tags.MODID + ".BiomeDetectorEvent")
public class CT_BiomeDetectorEvent implements IWorldEvent {

    private final BiomeDetectorEvent internal;

    public CT_BiomeDetectorEvent(BiomeDetectorEvent internal) {
        this.internal = internal;
    }

    @ZenDoc("Chunk x coordinate")
    @ZenMethod
    @ZenGetter("x")
    public int getX() {
        return this.internal.getChunk().x;
    }

    @ZenDoc("Chunk z coordinate")
    @ZenMethod
    @ZenGetter("z")
    public int getZ() {
        return this.internal.getChunk().z;
    }

    @ZenDoc("Block at the height map top of the given column inside the chunk (0-15)")
    @ZenMethod
    public IBlock getTopBlock(int x, int z){
        Chunk chunk = this.internal.getChunk();
        return CraftTweakerMC.getBlock(this.internal.getWorld(), chunk.x << 4 | x, chunk.getHeightValue(x, z), chunk.z << 4 | z);
    }

    @ZenDoc("Biome id (negative for pseudo tiles) the count type counted most, -1 if the type has no count")
    @ZenMethod
    public int getIdFor(String type) {
        return internal.getIdFor(type);
    }

    @ZenDoc("Count types of this chunk, which are the rule names of the detector in aaam_biomedetectors.cfg")
    @ZenMethod
    @ZenGetter("types")
    public String[] getCountTypes() {
        return internal.getCountTypes().toArray(new String[0]);
    }

    @ZenDoc("World of the scanned chunk")
    @ZenMethod
    @ZenGetter("world")
    public IWorld getWorld() {
        return CraftTweakerMC.getIWorld(this.internal.getWorld());
    }

    @ZenDoc("Biome counted most by the \"biome\" rules, can be null")
    @ZenMethod
    @ZenGetter("mainBiome")
    public IBiome getMainBiome() {
        Biome biome = this.internal.getMainBiome();
        return biome == null ? null : new MCBiome(biome);
    }

    @ZenDoc("Summed rule weight of the given count type for its most counted tile, 0 if it has none")
    @ZenMethod
    public int getCountFor(String type) {
        return internal.getCountFor(type);
    }

    @ZenDoc("Count type the chosen tile came from. Setting a biome from scripts makes it \"biome\", a pseudo tile no count type has \"custom\"")
    @ZenMethod
    @ZenGetter("chosenType")
    public String getChosenType(){
        return this.internal.getChosenType();
    }

    @ZenDoc("Chooses the tile the given count type counted most. Has to be one of types")
    @ZenMethod
    @ZenSetter("chosenType")
    public void setChosenType(String type){
        if(!this.internal.setChosenType(type))
            CraftTweakerAPI.logWarning("AAAM BiomeDetectorEvent setting type to " + type + ", not valid, ignoring");
    }

    @ZenDoc("Chosen biome id, negative for pseudo tiles")
    @ZenMethod
    @ZenGetter("chosenId")
    public int getChosenId() {
        return internal.getChosenBiomeId();
    }

    @ZenDoc("Sets the chosen biome id, negative for pseudo tiles")
    @ZenMethod
    @ZenSetter("chosenId")
    public void setChosenId(int id) {
        internal.setChosenBiomeId(id);
    }

    private static final Map<String, ResourceLocation> locs = new HashMap<>();

    @ZenDoc("Chooses the tile of the biome with the given registry name, like \"minecraft:plains\"")
    @ZenMethod
    @ZenSetter("chosenBiome")
    public void setChosenBiome(String biomeName){
        Biome biome = ForgeRegistries.BIOMES.getValue(locs.computeIfAbsent(biomeName, ResourceLocation::new));
        if(biome != null) this.setChosenId(Biome.getIdForBiome(biome));
        else CraftTweakerAPI.logWarning("AAAM BiomeDetectorEvent didnt find biome named " + biomeName + ", ignoring");
    }

    @ZenDoc("Chooses the pseudo tile with the given name, like \"lava\" or \"ravine\"")
    @ZenMethod
    @ZenSetter("chosenTile")
    public void setChosenTile(String tileName) {
        int id = ExtTileIdMap.instance().getPseudoBiomeID(tileName);
        if(id != ExtTileIdMap.NOT_FOUND) this.setChosenId(id);
        else CraftTweakerAPI.logWarning("AAAM BiomeDetectorEvent didnt find id for tile named " + tileName + ", ignoring");
    }

    @ZenDoc("Biome registry name or pseudo tile name of the chosen tile")
    @ZenMethod
    @ZenGetter("chosenTile")
    public String getChosenTile() {
        int id = this.getChosenId();
        if(id >= 0){
            Biome biome = Biome.getBiome(id);
            if(biome == null || biome.getRegistryName() == null) return "BIOME_NOT_FOUND";
            return biome.getRegistryName().toString();
        }
        else if(id == -1) return "NOT_FOUND";
        else return ExtTileIdMap.instance().getPseudoBiomeName(id);
    }

    public static class CT_EventForwarder {
        @SubscribeEvent
        public static void onBiomeDetect(BiomeDetectorEvent event) {
            if (CT_BiomeDetectorExpansion.hasBiomeDetectorHandlers())
                CT_BiomeDetectorExpansion.publishBiomeDetector(new CT_BiomeDetectorEvent(event));
        }
    }
}
