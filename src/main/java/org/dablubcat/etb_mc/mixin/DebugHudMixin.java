package org.dablubcat.etb_mc.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.DebugHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.generator.Generators;
import org.dablubcat.etb_mc.misc.CameraControl;
import org.dablubcat.etb_mc.util.ETBMCRegistries;
import org.dablubcat.etb_mc.world.dimension.ModDimensions;
import org.dablubcat.etb_mc.generator.custom.LobbyGenerator;
import org.dablubcat.etb_mc.world.generator.Generator;
import org.dablubcat.util.Colors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(DebugHud.class)
@Environment(EnvType.CLIENT)
public abstract class DebugHudMixin {
    @Inject(
            method = "getLeftText()Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void addLeftText(CallbackInfoReturnable<List<String>> cir) {
        List<String> text = new ArrayList<>(cir.getReturnValue());

        text.add("");
        text.add(Colors.GREEN + "ETBMC Debug");

        generatorDebug(text);
        cameraDebug(text);

        cir.setReturnValue(text);
    }

    private void generatorDebug(List<String> text) {
        MinecraftClient client = MinecraftClient.getInstance();

        ClientPlayerEntity player = client.player;
        if (player == null) {
            text.add(Colors.RED + "Failed to get Player");
            return;
        }

        World world = player.getWorld();
        if (world == null) {
            text.add(Colors.RED + "Failed to get ClientWorld");
            return;
        }

        RegistryKey<World> key = world.getRegistryKey();
        if (!ETBMCRegistries.WORLD_GENERATOR.containsKey(key)) return;
        Generator generator = ETBMCRegistries.WORLD_GENERATOR.get(key);
        text.add("Generator Debug:");
        generator.addDebug(text);
    }

    private void cameraDebug(List<String> text) {
        if (!CameraControl.camera_free) return;

        text.add("Camera Debug:");
        text.add(String.format(
                "Position: %s, %s, %s",
                CameraControl.camera_pos.x,
                CameraControl.camera_pos.y,
                CameraControl.camera_pos.z
        ));
        text.add(String.format(
                "Velocity: %s, %s, %s",
                CameraControl.camera_vel.x,
                CameraControl.camera_vel.y,
                CameraControl.camera_vel.z
        ));

    }
}
