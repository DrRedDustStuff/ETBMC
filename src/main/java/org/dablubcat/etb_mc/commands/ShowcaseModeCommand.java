package org.dablubcat.etb_mc.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.dablubcat.etb_mc.ETBMCData;
import org.dablubcat.etb_mc.atlas.Constant;

import java.util.List;
import java.util.Objects;

import static net.minecraft.server.command.CommandManager.literal;

public class ShowcaseModeCommand {


    public static void register() {
        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    literal("showcase")
                            .requires(source -> source.hasPermissionLevel(Constant.PermissionLevel.OWNER))
                            .then(literal("true").executes(ShowcaseModeCommand::execute))
                            .then(literal("false").executes(ShowcaseModeCommand::execute))
            );
        }));
    }

    public static int execute(CommandContext<ServerCommandSource> context) {
        List<ParsedCommandNode<ServerCommandSource>> nodes = context.getNodes();
        ServerPlayerEntity player = context.getSource().getPlayer();

        if (player == null) return 1;

        String showcase_enabled = nodes.get(1).getNode().getName();

        player.sendMessage(Text.translatable("command.etb_mc.showcase_text", showcase_enabled));

        ETBMCData.SHOWCASE_ENABLED = Objects.equals(showcase_enabled, "true");

        return Command.SINGLE_SUCCESS;
    }
}
