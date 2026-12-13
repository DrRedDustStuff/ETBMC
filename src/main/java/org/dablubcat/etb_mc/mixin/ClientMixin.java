package org.dablubcat.etb_mc.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.misc.CameraControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
@Environment(EnvType.CLIENT)
public abstract class ClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void clientTick(CallbackInfo ci) {
        CameraControl.tick();
    }
}
