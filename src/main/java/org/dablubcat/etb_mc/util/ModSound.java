package org.dablubcat.etb_mc.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public final class ModSound {
    private static final net.minecraft.client.MinecraftClient client = MinecraftClient.getInstance();

    public static void playSound(ServerWorld world, BlockPos pos, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.playSound(sound, volume, pitch);
        }
    }
}
