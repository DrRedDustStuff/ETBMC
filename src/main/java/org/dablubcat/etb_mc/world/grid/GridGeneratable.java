package org.dablubcat.etb_mc.world.grid;

import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.ETBMC;

import java.util.ArrayList;
import java.util.Optional;

public abstract class GridGeneratable implements Cloneable {
    public GridPosition position = new GridPosition(0,0);
    public GridSize size = new GridSize(1,1);
    public Identifier structure;
    public WorldChunk chunk;
    public float WEIGHT;
    public ArrayList<ClaimedGrid> personalClaims = new ArrayList<>();

    public GridGeneratable setWeight(float weight) {
        this.WEIGHT = weight;
        return this;
    }

    public float getWeight() {
        return this.WEIGHT*this.size.getArea();
    }

    public GridPosition getPosition() { return this.position; }
    public void setPosition(int x, int y) {
        this.position.setX(x);
        this.position.setY(y);
    }

    public GridGeneratable makeNew(GridPosition position, WorldChunk chunk) {
        try {
            return this.clone().setPosition(position).setChunk(chunk).setWeight(this.WEIGHT);
        } catch (Exception e) {
            ETBMC.LOGGER.warn("[GridGeneratable] could not clone");
            return this.alternativeMakeNew(position);
        }
    }

    private GridGeneratable setChunk(WorldChunk chunk) {
        this.chunk = chunk;
        return this;
    }

    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return null;
    }

    public Class<? extends GridGeneratable> getRaw() {
        return this.getClass();
    }

    public GridGeneratable setPosition(GridPosition position) {
        this.position = position;
        return this;
    }

    public void generate(World world, GridPosition origin) {
        return;
    }

    public boolean claim(GridBuffer buffer, GridPosition origin) {
        return buffer.claimArea(position, this.size, this);
    }

    @Override
    protected GridGeneratable clone() throws CloneNotSupportedException {
        GridGeneratable generatable = (GridGeneratable) super.clone();
        generatable.position = this.position;
        return generatable;
    }

    public static void generateDebug(World world, GridPosition origin, GridSize size) {
        world.setBlockState(origin.blockPosition(32).add(0, 0, 0), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(32).add(1,0,0), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(32).add(0,0,1), ETBMCData.BlockStates.GREEN_WOOL);

        world.setBlockState(origin.blockPosition(32).add(size.blockX()-2,0,1), ETBMCData.BlockStates.GREEN_WOOL);
        world.setBlockState(origin.blockPosition(32).add(1,0,size.blockZ()-2), ETBMCData.BlockStates.GREEN_WOOL);

        world.setBlockState(origin.blockPosition(32).add(size.blockX()-1, 0, size.blockZ()-1), ETBMCData.BlockStates.ORANGE_WOOL);
        world.setBlockState(origin.blockPosition(32).add(size.blockX()-2, 0, size.blockZ()-1), ETBMCData.BlockStates.ORANGE_WOOL);
        world.setBlockState(origin.blockPosition(32).add(size.blockX()-1, 0, size.blockZ()-2), ETBMCData.BlockStates.ORANGE_WOOL);
    }

    public static void placeStructure(GridPosition position, Identifier structure, World world, int up) {
        if (structure == null) {
            return;
        }

        MinecraftServer server = world.getServer();
        if (server == null) {
            return;
        }
        StructureTemplateManager manager = server.getStructureTemplateManager();

        Optional<StructureTemplate> optional = manager.getTemplate(structure);
        if (optional.isEmpty()) {
            return;
        }
        StructureTemplate template = optional.get();

        StructurePlacementData placement = new StructurePlacementData()
                .setRotation(BlockRotation.NONE)
                .setMirror(BlockMirror.NONE)
                .setIgnoreEntities(true);

        template.place((ServerWorldAccess) world, position.blockPosition(16).up(up), position.blockPosition(16).up(up), placement, world.getRandom(), Block.NOTIFY_ALL);
    }

    public final boolean CLAIM = false;
}
