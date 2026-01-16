package org.dablubcat.etb_mc.hud;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ModDebugHud {
    public static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client.world == null) { return; }
        });
    }
}
