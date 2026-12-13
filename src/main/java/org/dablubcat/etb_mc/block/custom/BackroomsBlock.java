package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.event.GameEvent;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;

import java.util.List;
import java.util.Objects;

public class BackroomsBlock extends Block {
    public static final BooleanProperty IS_INSIDE_BACKROOMS = BooleanProperty.of("is_inside_backrooms");

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(IS_INSIDE_BACKROOMS);
    }

    public BackroomsBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(IS_INSIDE_BACKROOMS,false));
    }

    @Override
    @SuppressWarnings({"deprication"})
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        // this.settings.resistance(ModDimensions.isBackroomsDimension(world) ? -1f : this.resistance);
        super.onBlockAdded(state, world, pos, oldState, notify);
        setDefaultState(getDefaultState().with(IS_INSIDE_BACKROOMS,ModDimensions.isBackroomsDimension(world)));
    }


    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!state.get(IS_INSIDE_BACKROOMS)) {
            this.spawnBreakParticles(world, player, pos, state);
            world.emitGameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Emitter.of(player, state));
        }
        this.onBreakInsideBackrooms(world, pos, state, player);
        return state;
    }

    public void onBreakInsideBackrooms(World world, BlockPos pos, BlockState state, PlayerEntity player) {
    }

    @Override
    public void onBroken(WorldAccess world, BlockPos pos, BlockState state) {
        super.onBroken(world, pos, state);
        if (state.get(IS_INSIDE_BACKROOMS)) {
            world.setBlockState(pos,state,3);
        }
    }
}
