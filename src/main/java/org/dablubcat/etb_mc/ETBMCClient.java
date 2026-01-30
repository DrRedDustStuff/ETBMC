package org.dablubcat.etb_mc;

import net.fabricmc.api.ClientModInitializer;

public class ETBMCClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ETBMCData.IS_DEDICATED_SERVER = false;

    }
}
