package org.dablubcat.etb_mc.util;


import net.minecraft.entity.passive.PandaEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.dablubcat.etb_mc.world.generator.Generator;

import java.util.HashMap;

public class ETBMCRegistries {
    public static final HashMap<Identifier, Generator> GENERATOR = new HashMap<>();
    public static final HashMap<RegistryKey<World>, Generator> WORLD_GENERATOR = new HashMap<>();

    public static <K,V> V register(HashMap<K, V> registry, K identifier, V item) {
        registry.put(identifier, item);
        return item;
    }

    public static void init() {
        for (Identifier identifier : GENERATOR.keySet()) {
            Generator generator = GENERATOR.get(identifier);
            generator.field_23 = identifier;
            ETBMCRegistries.register(ETBMCRegistries.WORLD_GENERATOR, generator.getWorldKey(), generator);
        }
    }
}
