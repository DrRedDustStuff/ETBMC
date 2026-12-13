package org.dablubcat.etb_mc;

import net.fabricmc.api.ModInitializer;

import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.block.ModBlocks;
import org.dablubcat.etb_mc.commands.ModCommands;
import org.dablubcat.etb_mc.generator.Generators;
import org.dablubcat.etb_mc.item.ModItemGroups;
import org.dablubcat.etb_mc.item.ModItems;
import org.dablubcat.etb_mc.misc.BackroomsChatBot;
import org.dablubcat.etb_mc.sound.ModSounds;
import org.dablubcat.etb_mc.util.ETBMCRegistries;
import org.dablubcat.etb_mc.util.ModEventRegister;
import org.dablubcat.etb_mc.world.generator.GeneratorManager;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
		ModEventRegister.register();
		ModSounds.register();
		Generators.register();

		ETBMCRegistries.init();
		GeneratorManager.register();

		BackroomsChatBot.register();
	}

	@Contract("_ -> new")
	public static @NotNull Identifier getId(String id) {
		return Identifier.of(MOD_ID, id);
	}
}