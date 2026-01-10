package org.dablubcat.blubcats_furniture.mixin;

import net.minecraft.server.MinecraftServer;
import org.dablubcat.blubcats_furniture.BlubcatsFurniture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class ExampleMixin {
    @Inject(at = @At("HEAD"), method = "loadWorld")
    private void init(CallbackInfo info) {
        BlubcatsFurniture.LOGGER.info("Loaded a world? why tho");
    }
}