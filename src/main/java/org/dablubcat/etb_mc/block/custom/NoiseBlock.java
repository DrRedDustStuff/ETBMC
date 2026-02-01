package org.dablubcat.etb_mc.block.custom;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class NoiseBlock extends BackroomsBlock {

    private final SoundEvent sound;
    private final int tickDelay = 20;

    public NoiseBlock(RegistryEntry.Reference<SoundEvent> sound, Settings settings) {
        super(settings);
        this.sound = sound.value();
    }
    public NoiseBlock(SoundEvent sound, Settings settings) {
        super(settings);
        this.sound = sound;
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        if (!world.isClient) world.scheduleBlockTick(pos, this, tickDelay);
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        world.playSoundAtBlockCenter(pos, sound, SoundCategory.AMBIENT, 0.8f, 1f, true);

        world.scheduleBlockTick(pos, this, tickDelay);
    }
}
