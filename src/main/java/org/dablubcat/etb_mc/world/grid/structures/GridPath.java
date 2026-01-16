package org.dablubcat.etb_mc.world.grid.structures;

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
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.grid.GridGeneratable;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.dablubcat.etb_mc.world.grid.GridSize;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class GridPath extends GridGeneratable {
    public GridPathGeneration generation;

    public GridPath(@Nullable Identifier structure) {
        this.structure = structure;
        this.size = new GridSize(0,0);
    }

    @Override
    public GridGeneratable alternativeMakeNew(GridPosition position) {
        GridPath n = new GridPath(this.structure);
        n.setPosition(position);
        return n;
    }

    @Override
    public void generate(World world) {
        this.generation = GridPathGeneration.random(world.getRandom());
        GridGeneratable.generateDebug(world, this.position);
        this.generateDebugWall(world, this.position, this.generation);

        if (this.structure == null) {
            return;
        }

        MinecraftServer server = world.getServer();
        if (server == null) {
            return;
        }
        StructureTemplateManager manager = server.getStructureTemplateManager();

        Optional<StructureTemplate> optional = manager.getTemplate(this.structure);
        if (optional.isEmpty()) {
            return;
        }
        StructureTemplate template = optional.get();


        StructurePlacementData placement = new StructurePlacementData()
                .setRotation(BlockRotation.NONE)
                .setMirror(BlockMirror.NONE)
                .setIgnoreEntities(true);

        template.place((ServerWorldAccess) world, this.position.blockPosition(1), this.position.blockPosition(1), placement, world.getRandom(), Block.NOTIFY_ALL);
    }

    private void generateDebugWall(World world, GridPosition origin, GridPathGeneration generation) {
        //                                                                               x    #    y
        if (generation.get(0)) {  world.setBlockState(origin.blockPosition(11).add(0,0,0), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(1)) {  world.setBlockState(origin.blockPosition(11).add(0,0,3), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(2)) {  world.setBlockState(origin.blockPosition(11).add(0,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(3)) {  world.setBlockState(origin.blockPosition(11).add(3,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(4)) {  world.setBlockState(origin.blockPosition(11).add(7,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(5)) {  world.setBlockState(origin.blockPosition(11).add(7,0,3), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(6)) {  world.setBlockState(origin.blockPosition(11).add(7,0,0), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(7)) {  world.setBlockState(origin.blockPosition(11).add(3,0,0), ETBMCData.BlockStates.RED_WOOL); }
    }
}
