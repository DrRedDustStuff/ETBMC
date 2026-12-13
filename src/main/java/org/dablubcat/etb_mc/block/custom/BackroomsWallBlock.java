package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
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
import org.dablubcat.etb_mc.item.ModItems;

public class BackroomsWallBlock extends BackroomsBlock {
    public static final VoxelShape SHAPE = Block.createCuboidShape(0,0,0, 16,16,16);

    public static final BooleanProperty IS_BOTTOM = BooleanProperty.of("is_bottom");

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(IS_BOTTOM);
    }

    public BackroomsWallBlock(Settings settings) {
        super(settings);
        setDefaultState(this.getStateManager().getDefaultState().with(IS_BOTTOM, false));
    }

    @Override
    protected void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        this.update(world, pos);

        super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!oldState.isOf(state.getBlock())) {
            super.onBlockAdded(state, world, pos, oldState, notify);
            this.update(world, pos);
        }
    }

    private void update(World world, BlockPos pos) {
        world.setBlockState(pos, getDefaultState()
                .with(IS_BOTTOM, isBottom(world, pos)));
    }

    @Override
    public void onBreakInsideBackrooms(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        player.getInventory().offerOrDrop(ModItems.WALLPAPER_ITEM.getDefaultStack());
    }

    private boolean isBottom(World world, BlockPos pos) {
        return world.getBlockState(pos.down(1)).isOf(ModBlocks.BACKROOMS_CARPET);
    }

    @Override
    @SuppressWarnings({"deprication"})
    public VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos) {
        return SHAPE;
    }
}
