package org.dablubcat.etb_mc.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.TeleportCommand;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import org.dablubcat.etb_mc.misc.CameraControl;
import org.dablubcat.etb_mc.util.ETBMCRegistries;
import org.dablubcat.etb_mc.world.generator.Generator;

import java.util.List;
import java.util.Objects;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class DebugCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    literal("etb_mc")
                            .requires(source -> source.hasPermissionLevel(4))
                            .then(literal("generate")
                                    .then(argument("generator", StringArgumentType.word())
                                            .then(argument("position_x", IntegerArgumentType.integer())
                                            .then(argument("position_z", IntegerArgumentType.integer())
                                                    .then(argument("size_x", IntegerArgumentType.integer(1))
                                                    .then(argument("size_z", IntegerArgumentType.integer(1))
                                                            .executes(DebugCommand::generate)
                                                    ))
                                                    .executes(DebugCommand::generate))
                                            )))
                            .then(literal("camera_free")
                                    .then(argument("toggle", BoolArgumentType.bool()).executes(DebugCommand::cameraFree)))
                            .then(literal("camera_vel")
                                    .then(argument("add", Vec3ArgumentType.vec3()).executes(DebugCommand::cameraVelocity)))
            );
        }));
    }

    public static int cameraFree(CommandContext<ServerCommandSource> context) {
        CameraControl.set_free(
                BoolArgumentType.getBool(context, "toggle"),
                Objects.requireNonNull(context.getSource().getPlayer()).getEyePos());

        return Command.SINGLE_SUCCESS;
    }

    public static int cameraVelocity(CommandContext<ServerCommandSource> context) {
        CameraControl.camera_vel = Vec3ArgumentType.getVec3(context, "add");

        return Command.SINGLE_SUCCESS;
    }

    public static int generate(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        boolean calledByPlayer = player != null;

        int x = context.getArgument("position_x",Integer.class);
        int z = context.getArgument("position_z",Integer.class);


        int width = 1;
        int depth = 1;

        List<ParsedCommandNode<ServerCommandSource>> nodes = context.getNodes();
        boolean hasSize = nodes.size() == 7;
        if (hasSize) {
            width = context.getArgument("size_x",Integer.class);
            depth = context.getArgument("size_z",Integer.class);
        }

        String[] generatorKey = StringArgumentType.getString(context, "generator").split(":",1);
        Identifier generatorId = Identifier.of(generatorKey[0],generatorKey[1]);

        ServerWorld world = context.getSource().getWorld();
        WorldChunk chunk = world.getChunk(x,z);

        Generator generator = ETBMCRegistries.GENERATOR.get(generatorId);


        if (generator == null) {
            if (calledByPlayer) player.sendMessage(Text.literal("Generator does not exist, Please make sure you wrote the generator id correctly"));
            return Command.SINGLE_SUCCESS;
        }

        for (int px = 0; px < width; px++)
            for (int pz = 0; pz < depth; pz++)
                generator.generateChunk(world,chunk,new ChunkPos(px,pz));

        return Command.SINGLE_SUCCESS;
    }

}
