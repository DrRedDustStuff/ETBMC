package org.dablubcat.etb_mc.misc;

import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.dablubcat.etb_mc.ETBMC;

import java.awt.*;
import java.util.*;

public class BackroomsChatBot {
    private static final String COMMAND_PREFIX = "=";
    private static final String NAME = "BackroomsBot";
    private static final HashMap<String, ChatBotCommand> commands = new HashMap<>();

    public static ChatBotCommand add(String name, ChatBotCommand command) {
        return commands.put(name, command);
    }

    public static void register() {
        ETBMC.LOGGER.info("Registering Backrooms Chat Bot");

        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            String message_string = Objects.requireNonNull(message.getContent().getLiteralString());

            if (message_string.equalsIgnoreCase("hello") | message_string.equalsIgnoreCase("helo")) {
                hello(sender.getServer(),sender);
            }

            if (!message_string.startsWith(COMMAND_PREFIX)) return;
            call(sender, message.getContent().getLiteralString());
        });
    }

    private static void hello(MinecraftServer server, ServerPlayerEntity player) {
        sendMessage(server, "@a", "'text': '<%s>: Hello %s'".formatted(NAME,player.getDisplayName().getString()));
    }

    private static void call(ServerPlayerEntity player, String raw_message) {
        if (raw_message.equalsIgnoreCase("hello")) hello(player.getServer(), player);
        String[] cmd = raw_message.split(" ", 1);
        if (!commands.containsKey(cmd[0])) return;
        String[] params = parse(cmd[1]);

        CommandReturn result = commands.get(cmd[0]).onCommandCalled(player.getServer(), player, params);
        if (result.equals(CommandReturn.FAIL)) {
            sendMessage(Objects.requireNonNull(player.getServer()), Objects.requireNonNull(player.getDisplayName()).getString(), "'text': '<%s>: Bot command Failed', 'color':'red'".formatted(NAME));
        }
    }

    private static String[] parse(String string) {
        ArrayList<String> params = new ArrayList<>();
        String collected = "";

        boolean parsing = true;
        int idx = -1;
        while (parsing) {
            idx++;
            if (idx > string.length()) {
                params.add(collected);
                parsing = false;
                continue;
            }
            String c = String.valueOf(string.charAt(idx));
            if (c.equals(" ")) {
                if (collected.startsWith("\"") && collected.endsWith("\""))
                    params.add(collected.substring(1, collected.length() - 1));
                else
                    params.add(collected);
            } else {
                collected += c;
            }
        }
        return (String[]) params.toArray();
    }

    private static void sendMessage(MinecraftServer server, String to, String message) {
        server.getCommandManager().executeWithPrefix(
                server.getCommandSource(),
                "tellraw " + to + " {" + message.replace('\'', '"') + "}"
        );
    }

    public enum CommandReturn {
        SUCCEED,
        FAIL,
    }

    @FunctionalInterface
    public interface ChatBotCommand {
        CommandReturn onCommandCalled(MinecraftServer server, ServerPlayerEntity player, String[] params);
    }
}
