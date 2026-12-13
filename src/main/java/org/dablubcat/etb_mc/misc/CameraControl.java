package org.dablubcat.etb_mc.misc;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.joml.Quaternionf;

import java.util.HashSet;

public abstract class CameraControl {
    public static Vec3d camera_pos = new Vec3d(0,0,0);
    public static double start_y = 0;
    public static boolean camera_free = false;
    public static Vec3d camera_vel = new Vec3d(0,0,0);
    public static PlayerEntity player;
    public static Vec3d player_static = new Vec3d(0,0,0);
    public static int playing_animation = 0;

    private static final double MAX_VELOCITY = 256;
    private static final double GRAVITY = -1.94;
    private static final double DELTA_MUL = 0.05;

    private static final RegistryKey<World> TARGET_WORLD = ModDimensions.BACKROOMS_LEVEL_KEY;

    public static void enable_free(Vec3d cam) {
        camera_pos = cam;
        player_static = cam;
        camera_vel = new Vec3d(0,0,0);
        start_y = cam.getY();
        camera_free = true;
    }

    public static void disable_free() {
        camera_free = false;
    }

    public static void set_free(boolean value, Vec3d cam) {
        if (value) {
            enable_free(cam);
        } else {
            disable_free();
        }
    }

    public static void startNoclipAnimation(PlayerEntity playerEntity) {
        playing_animation = 1;
        player = playerEntity;

        enable_free(playerEntity.getEyePos());
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!camera_free) return;
        client.options.hudHidden = true;
        if ((playing_animation == 2)
                && (client.world != null && client.player != null)
                && (client.currentScreen != null)) {
                return;
        }

        camera_vel = camera_vel.add(0, GRAVITY, 0);
        camera_vel = new Vec3d(camera_vel.x, Math.clamp(camera_vel.y, -MAX_VELOCITY, MAX_VELOCITY), camera_vel.z);

        camera_pos = camera_pos.add(camera_vel.multiply(DELTA_MUL));
        camera_pos = new Vec3d(camera_pos.x, Math.max(camera_pos.y, 0.0), camera_pos.z);

        if (playing_animation == 0) return;

        if ((camera_pos.y < start_y - 5) && (playing_animation == 1)) {
            playing_animation = 2;
            transfer();
        }

        else if (playing_animation == 2) {
            teleport_to(player_static.getX(), 17, player_static.getZ());
            if (camera_pos.y <= 17) playing_animation = 3;
        }

        else if (playing_animation == 3) {
            disable_free();
            playing_animation = 0;
            client.options.hudHidden = false;
        }
    }

    public static void transfer() {
        MinecraftServer server = player.getServer();
        assert server != null;
        ServerWorld targetWorld = server.getWorld(TARGET_WORLD);

        assert targetWorld != null;
        player.teleport(
                targetWorld,
                player_static.getX(), 4, player_static.getZ(),
                new HashSet<>(), player.getYaw(),player.getPitch()
        );

        camera_pos = player.getEyePos();
        camera_pos = camera_pos.add(0,50,0);

        player_static = new Vec3d(camera_pos.x, 19, camera_pos.z);
    }

    public static void teleport_to(double x, double y, double z) {
        player.teleport(x,y,z, false);
    }
}
