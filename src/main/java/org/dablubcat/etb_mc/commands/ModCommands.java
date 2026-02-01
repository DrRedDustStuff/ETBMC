package org.dablubcat.etb_mc.commands;

import org.dablubcat.etb_mc.ETBMC;

public class ModCommands {
    public static void register() {
        ETBMC.LOGGER.info("Registering Commands");
        NoclipCommand.register();
        ShowcaseModeCommand.register();
    }
}
