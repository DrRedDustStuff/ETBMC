package org.dablubcat.etb_mc.block.custom;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.ModBlocks;

public class BackroomsPitfallsBlock extends BackroomsBlock {
    public static final VoxelShape VOXEL_H = Block.createCuboidShape(0, 0, 6, 16, 16, 10);
    public static final VoxelShape VOXEL_V = Block.createCuboidShape(6, 0, 0, 10, 16, 16);
    public static final VoxelShape VOXEL_CENTER = VoxelShapes.union(VOXEL_H, VOXEL_V);

    public static final BooleanProperty H = BooleanProperty.of("h");
    public static final BooleanProperty V = BooleanProperty.of("v");
    public static final BooleanProperty IS_TOP = BooleanProperty.of("is_top");

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
        ETBMC.LOGGER.info("Stepped on pitfalls {} pos {}", entity, pos);
        super.onSteppedOn(world, pos, state, entity);
    }

    public BackroomsPitfallsBlock(Settings settings) {
        super(settings);
        setDefaultState(this.getStateManager().getDefaultState().with(H, true).with(V, true).with(IS_TOP, true));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(H);
        builder.add(V);
        builder.add(IS_TOP);
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!oldState.isOf(state.getBlock())) {
            super.onBlockAdded(state, world, pos, oldState, notify);
            this.updateState(world, pos);
        }
    }

    @Override
    @SuppressWarnings({"deprication"})
    public void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        this.updateState(world, pos);

        super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
    }

    public void updateState(World world, BlockPos pos) {
        boolean h = isH(world, pos);
        boolean v = isV(world, pos);
        boolean top = isTop(world, pos);
        world.setBlockState(pos, getDefaultState()
                .with(H, h)
                .with(V, v)
                .with(IS_TOP, top));
    }

    private boolean isTop(World world, BlockPos pos) {
        return world.getBlockState(pos.up(1)).isOf(Blocks.AIR);
    }

    private boolean isH(World world, BlockPos pos) {
        return world.getBlockState(pos.east(1)).isOf(ModBlocks.BACKROOMS_PITFALLS) || world.getBlockState(pos.west(1)).isOf(ModBlocks.BACKROOMS_PITFALLS);
    }
    private boolean isV(World world, BlockPos pos) {
        return world.getBlockState(pos.north(1)).isOf(ModBlocks.BACKROOMS_PITFALLS) || world.getBlockState(pos.south(1)).isOf(ModBlocks.BACKROOMS_PITFALLS);
    }

    @Override
    @SuppressWarnings({"deprication"})
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getVoxelShape(state);
    }

    @Override
    @SuppressWarnings({"deprication"})
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return getVoxelShape(state);
    }

    private VoxelShape getVoxelShape(BlockState state) {
        boolean h = state.get(H);
        boolean v = state.get(V);
        if (h && v) {
            return VOXEL_CENTER;
        } else if (v) {
            return VOXEL_V;
        } else if (h) {
            return VOXEL_H;
        } else {
            return VOXEL_CENTER;
        }
    }
}
