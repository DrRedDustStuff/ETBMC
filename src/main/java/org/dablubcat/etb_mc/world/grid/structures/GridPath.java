package org.dablubcat.etb_mc.world.grid.structures;

import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.world.grid.GridGeneratable;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.dablubcat.etb_mc.world.grid.GridSize;
import org.jetbrains.annotations.Nullable;

public class GridPath extends GridGeneratable {
    public GridPathGeneration generation;

    public GridPath(@Nullable Identifier structure, float weight) {
        this.structure = structure;
        this.size = new GridSize(1,1);
        this.WEIGHT = weight;
    }

    @Override
    public GridGeneratable alternativeMakeNew(GridPosition position) {
        return new GridPath(this.structure, this.WEIGHT).setPosition(position);
    }

    @Override
    public void generate(World world, GridPosition origin) {
        this.generation = GridPathGeneration.random(world.getRandom());
        GridGeneratable.generateDebug(world, this.position, this.size);
        // this.generateDebugWall(world, this.position, this.generation);

        GridGeneratable.placeStructure(origin, this.structure, world, 0);
    }

    private void generateDebugWall(World world, GridPosition origin, GridPathGeneration generation) {
        //                                                                               x    #    y
        if (generation.get(0)) {  world.setBlockState(origin.blockPosition(33).add(0,0,0), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(1)) {  world.setBlockState(origin.blockPosition(33).add(0,0,3), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(2)) {  world.setBlockState(origin.blockPosition(33).add(0,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(3)) {  world.setBlockState(origin.blockPosition(33).add(3,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(4)) {  world.setBlockState(origin.blockPosition(33).add(7,0,7), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(5)) {  world.setBlockState(origin.blockPosition(33).add(7,0,3), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(6)) {  world.setBlockState(origin.blockPosition(33).add(7,0,0), ETBMCData.BlockStates.RED_WOOL); }
        if (generation.get(7)) {  world.setBlockState(origin.blockPosition(33).add(3,0,0), ETBMCData.BlockStates.RED_WOOL); }
    }
}
