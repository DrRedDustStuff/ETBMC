package org.dablubcat.etb_mc.commands;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import org.dablubcat.etb_mc.misc.CameraControl;

import java.util.Objects;

public class AnimationPlaybackCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    literal("animation_playback")
                            .requires(source -> source.hasPermissionLevel(4))
                            .then(literal("noclip").executes(AnimationPlaybackCommand::noclipAnimationPlayback))
            );
        }));
    }

    public static int noclipAnimationPlayback(CommandContext<ServerCommandSource> context) {
        CameraControl.startNoclipAnimation(
                Objects.requireNonNull(context.getSource().getPlayer())
        );

        return Command.SINGLE_SUCCESS;
    }
}
