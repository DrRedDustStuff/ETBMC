package org.dablubcat.etb_mc;

import net.fabricmc.api.DedicatedServerModInitializer;

public class ETBMCServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        ETBMCData.IS_DEDICATED_SERVER = true;
    }
}
