package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.sound.SoundSettings;
import org.dablubcat.etb_mc.util.ModSound;
import org.dablubcat.util.TimeTick;
import org.jetbrains.annotations.Nullable;

public class NoiseBlock extends BackroomsBlock {

    private final SoundEvent sound;
    private final SoundSettings soundSettings;
    private int tickDelay = 20;

    public NoiseBlock(RegistryEntry.Reference<SoundEvent> sound, TimeTick time, SoundSettings soundSettings, Settings settings) {
        super(settings);
        this.sound = sound.value();
        this.tickDelay = time.get();
        this.soundSettings = soundSettings;
    }

    public NoiseBlock(SoundEvent sound, TimeTick time, SoundSettings soundSettings, Settings settings) {
        super(settings);
        this.sound = sound;
        this.tickDelay = time.get();
        this.soundSettings = soundSettings;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state,
                         @Nullable LivingEntity placer, ItemStack itemStack) {
        if (!world.isClient) {
            world.scheduleBlockTick(pos, this, 0);
        }
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (!world.isClient && !oldState.isOf(state.getBlock())) {
            world.scheduleBlockTick(pos, this, 0);
        }
    }

    @Override
    public void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        this.play(state, world, pos);
        world.scheduleBlockTick(pos, this, tickDelay);
    }

    private void play(BlockState state, ServerWorld world, BlockPos pos) {
        if (!(world.getBlockState(pos) == state)) return;
        ModSound.playSound(
                world,
                pos,
                this.sound,
                SoundCategory.BLOCKS,
                this.soundSettings.v(),
                this.soundSettings.p()
        );
    }
}

