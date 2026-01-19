package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.ModBlocks;

public class BackroomsWallBlock extends BackroomsBlock {
    public static final VoxelShape SHAPE = Block.createCuboidShape(0,0,0, 16,16,16);

    public static final BooleanProperty IS_BOTTOM = BooleanProperty.of("is_bottom");

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(IS_BOTTOM);
    }

    public BackroomsWallBlock(Settings settings) {
        super(settings);
        setDefaultState(this.getStateManager().getDefaultState().with(IS_BOTTOM, false));
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        BlockState blockStateBelow = world.getBlockState(pos.down(1));
        if (!blockStateBelow.isOf(ModBlocks.BACKROOMS_WALL)) { world.setBlockState(pos, getDefaultState().with(IS_BOTTOM, true)); }
        BlockState blockStateAbove = world.getBlockState(pos.up(1));
        if (blockStateAbove.isOf(ModBlocks.BACKROOMS_WALL)) { world.setBlockState(pos.up(1), getDefaultState().with(IS_BOTTOM, false)); }
    }

    @Override
    @SuppressWarnings({"deprication"})
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        super.onStateReplaced(state, world, pos, newState, moved);
        BlockState blockStateAbove = world.getBlockState(pos.up(1));
        if (blockStateAbove.isOf(ModBlocks.BACKROOMS_WALL)) { world.setBlockState(pos.up(1), getDefaultState().with(IS_BOTTOM, true)); }
    }

    @Override
    @SuppressWarnings({"deprication"})
    public VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings({"deprication"})
    public boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction) {
        return !isSideVisible(state, stateFrom, direction);
    }

    private boolean isSideVisible(BlockState state, BlockState stateFrom, Direction direction) {
        if (!state.isOf(ModBlocks.BACKROOMS_WALL) || !state.get(IS_BOTTOM)) {
            return !super.isSideInvisible(state, stateFrom, direction);
        }
        return !stateFrom.isOf(Blocks.AIR);
    }
}
