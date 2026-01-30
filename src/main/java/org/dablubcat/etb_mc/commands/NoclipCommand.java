package org.dablubcat.etb_mc.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.DimensionArgumentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.ETBMC;
import org.dablubcat.etb_mc.atlas.Constant;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class NoclipCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    literal("noclip")
                            .requires(source -> source.hasPermissionLevel(Constant.PermissionLevel.FULL_OPS))
                            .then(argument("level", DimensionArgumentType.dimension())
                                    .executes(NoclipCommand::execute)
                            )
            );
        }));
    }

    public static int execute(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            ETBMC.LOGGER.info("Player is Null");
            return 1;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            ETBMC.LOGGER.info("Server is Null");
            return 1;
        }

        RegistryKey<World> targetWorldKey;
        try {
            targetWorldKey = DimensionArgumentType.getDimensionArgument(context, "level").getRegistryKey();
        } catch (CommandSyntaxException e) {
            ETBMC.LOGGER.info("Could not get Level");
            return 1;
        }

        ServerWorld targetWorld = server.getWorld(targetWorldKey);
        if (targetWorld == null) {
            ETBMC.LOGGER.info("Could not get TargetWorld");
            return 1;
        }

        player.teleport(
                targetWorld,
                player.getX(),
                targetWorld.getSpawnPos().getY(),
                player.getZ(),
                player.getYaw(),
                player.getPitch()
        );

        return Command.SINGLE_SUCCESS;
    }
}
