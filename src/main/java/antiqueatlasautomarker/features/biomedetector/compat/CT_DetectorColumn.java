package antiqueatlasautomarker.features.biomedetector.compat;

import antiqueatlasautomarker.Tags;
import crafttweaker.annotations.ZenDoc;
import crafttweaker.annotations.ZenRegister;
import crafttweaker.api.block.IBlockState;
import crafttweaker.api.minecraft.CraftTweakerMC;
import crafttweaker.api.world.IBiome;
import crafttweaker.api.world.IWorld;
import crafttweaker.mc1120.world.MCBiome;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenGetter;
import stanhebben.zenscript.annotations.ZenMethod;

import javax.annotation.Nullable;

@SuppressWarnings("unused")
@ZenRegister
@ZenDoc("The block column a custom biome detector condition is tested for. Gets reused, so don't keep a reference to it")
@ZenClass("mods." + Tags.MODID + ".DetectorColumn")
public class CT_DetectorColumn {
    private Chunk chunk;
    private int localX;
    private int localZ;
    private int top;
    @Nullable private Biome biome;
    private int groundLevel;

    CT_DetectorColumn set(Chunk chunk, int localX, int localZ, int top, @Nullable Biome biome, int groundLevel) {
        this.chunk = chunk;
        this.localX = localX;
        this.localZ = localZ;
        this.top = top;
        this.biome = biome;
        this.groundLevel = groundLevel;
        return this;
    }

    @ZenDoc("World x coordinate of the column")
    @ZenMethod
    @ZenGetter("x")
    public int getX() {
        return this.chunk.x << 4 | this.localX;
    }

    @ZenDoc("World z coordinate of the column")
    @ZenMethod
    @ZenGetter("z")
    public int getZ() {
        return this.chunk.z << 4 | this.localZ;
    }

    @ZenDoc("x coordinate of the column inside its chunk (0-15)")
    @ZenMethod
    @ZenGetter("localX")
    public int getLocalX() {
        return this.localX;
    }

    @ZenDoc("z coordinate of the column inside its chunk (0-15)")
    @ZenMethod
    @ZenGetter("localZ")
    public int getLocalZ() {
        return this.localZ;
    }

    @ZenDoc("Height map top: the lowest y above all light blocking blocks")
    @ZenMethod
    @ZenGetter("top")
    public int getTop() {
        return this.top;
    }

    @ZenDoc("Average ground level of the world")
    @ZenMethod
    @ZenGetter("groundLevel")
    public int getGroundLevel() {
        return this.groundLevel;
    }

    @ZenDoc("Biome of the column, can be null")
    @ZenMethod
    @ZenGetter("biome")
    public IBiome getBiome() {
        return this.biome == null ? null : new MCBiome(this.biome);
    }

    @ZenDoc("World of the scanned chunk")
    @ZenMethod
    @ZenGetter("world")
    public IWorld getWorld() {
        return CraftTweakerMC.getIWorld(this.chunk.getWorld());
    }

    @ZenDoc("Dimension id of the world")
    @ZenMethod
    @ZenGetter("dimension")
    public int getDimension() {
        return this.chunk.getWorld().provider.getDimension();
    }

    @ZenDoc("Block state at the given absolute y in this column")
    @ZenMethod
    public IBlockState getBlockState(int y) {
        return CraftTweakerMC.getBlockState(this.chunk.getBlockState(this.localX, y, this.localZ));
    }

    @ZenDoc("Block state at the given offset to top. -1 is the top solid block or water, 0 is above it")
    @ZenMethod
    public IBlockState getBlockStateAtTop(int offset) {
        return this.getBlockState(this.top + offset);
    }
}
