package org.dablubcat.etb_mc.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.dablubcat.etb_mc.misc.CameraControl;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
@Environment(EnvType.CLIENT)
public abstract class CameraMixin {

    @Inject(method = "getPos", at = @At("HEAD"), cancellable = true)
    private void getCameraPos(CallbackInfoReturnable<Vec3d> cir) {
        if (!CameraControl.camera_free) return;
        cir.setReturnValue(CameraControl.camera_pos);
    }
}
