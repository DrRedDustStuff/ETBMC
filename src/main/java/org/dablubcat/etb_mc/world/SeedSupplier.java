package org.dablubcat.etb_mc.world;

import net.minecraft.server.MinecraftServer;

@FunctionalInterface
public interface SeedSupplier {
    long get(MinecraftServer server);
}
