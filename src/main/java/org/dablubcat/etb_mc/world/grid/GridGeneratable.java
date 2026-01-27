package org.dablubcat.etb_mc.world.grid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.Structure;
import org.apache.logging.log4j.core.jmx.Server;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.ETBMC;
import org.joml.Vector2i;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class GridGeneratable {
    public GridSize size = new GridSize(1,1);
    public Identifier structure;
    public StructureTemplate structureTemplate;
    public float WEIGHT;
    public ArrayList<ClaimedGrid> personalClaims = new ArrayList<>();

    public void setTemplate(StructureTemplate template) {
        this.structureTemplate = template;
    }

    public GridGeneratable setWeight(float weight) {
        this.WEIGHT = weight;
        return this;
    }

    public float getWeight() {
        return this.WEIGHT*this.size.getArea();
    }

    public Class<? extends GridGeneratable> getRaw() {
        return this.getClass();
    }

    public void generate(World world, GridPosition origin) {
        return;
    }

    public boolean claim(GridBuffer buffer, GridPosition origin) {
        return buffer.claimArea(origin, this.size);
    }

    private static class Container<T, K> {
        private T t;
        private K k;
        public Container(T t, K k) {
            this.t = t;
            this.k = k;
        }
        public T getT() {
            return this.t;
        }
        public K getK() {
            return this.k;
        }
    }

    private static Container<Vector2i, BlockState> offset(int x, int y, BlockState state) {
        return new Container<>(new Vector2i(x, y), state);
    }

    public static void generateDebug(World world, GridPosition origin, GridSize size) {
        int height = 48;
        List<Container<Vector2i, BlockState>> offsets = List.of(
                offset(0,0, ETBMCData.BlockStates.GREEN_WOOL),
                offset(1,0, ETBMCData.BlockStates.GREEN_WOOL),
                offset(0,1, ETBMCData.BlockStates.GREEN_WOOL),

                offset(size.blockX()-2,1, ETBMCData.BlockStates.GREEN_WOOL),
                offset(1,size.blockZ()-2, ETBMCData.BlockStates.GREEN_WOOL),

                offset(size.blockX()-1, size.blockZ()-1, ETBMCData.BlockStates.ORANGE_WOOL),
                offset(size.blockX()-2, size.blockZ()-1, ETBMCData.BlockStates.ORANGE_WOOL),
                offset(size.blockX()-1, size.blockZ()-2, ETBMCData.BlockStates.ORANGE_WOOL)
        );

        for (Container<Vector2i, BlockState> p : offsets) {
            world.setBlockState(origin.blockPosition(height).add(p.getT().x, 0, p.getT().y), p.getK());
        }
    }

    public static final StructurePlacementData placementData = new StructurePlacementData()
            .setRotation(BlockRotation.NONE)
            .setMirror(BlockMirror.NONE);

    public static void placeStructure(GridPosition position, StructureTemplate template, World world, int up) {
        if (template == null) {
            ETBMC.LOGGER.error("template is null! very bad");
            return;
        }
        template.place(
                (ServerWorldAccess) world,
                position.blockPosition(16+up),
                position.blockPosition(16+up),
                placementData,
                world.getRandom(),
                Block.NOTIFY_ALL);
    }
}
