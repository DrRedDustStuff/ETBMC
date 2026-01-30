package org.dablubcat.etb_mc;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.commands.ModCommands;
import org.dablubcat.etb_mc.item.ModItemGroups;
import org.dablubcat.etb_mc.item.ModItems;
import org.dablubcat.etb_mc.world.grid.GridGeneratorRegister;
import org.dablubcat.etb_mc.world.grid.GridPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.io.IOException;

public class ETBMC implements ModInitializer {
	public static final String MOD_ID = "etb_mc";
	public static final String MOD_NAME = "Escape the Backrooms";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	@Override
	public void onInitialize() {
		ModItemGroups.register();
		ModItems.register();
		ModBlocks.register();
		ModCommands.register();

		ServerLifecycleEvents.SERVER_STOPPING.register(this::onServerStop);
		ServerLifecycleEvents.SERVER_STARTING.register(this::onServerStart);
	}

	public void onServerStop(MinecraftServer server) {
		try {
			saveStuff(server);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void onServerStart(MinecraftServer server) {
		try {
			loadStuff(server);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public void saveStuff(MinecraftServer server) throws IOException {
		GridGeneratorRegister.onSave();
	}

	public void loadStuff(MinecraftServer server) throws IOException {
		GridGeneratorRegister.onLoad(server);
	}

	public static Identifier getId(String id) {
		return Identifier.of(MOD_ID, id);
	}
}