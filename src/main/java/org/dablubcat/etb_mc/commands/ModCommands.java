package org.dablubcat.etb_mc.commands;

import org.dablubcat.etb_mc.ETBMC;

public class ModCommands {
    public static void register() {
        NoclipCommand.register();
        ShowcaseModeCommand.register();
        DebugCommand.register();
        AnimationPlaybackCommand.register();
    }
}
