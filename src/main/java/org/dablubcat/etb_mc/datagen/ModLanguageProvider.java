package org.dablubcat.etb_mc.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import org.dablubcat.etb_mc.datagen.language_providers.*;

public class ModLanguageProvider {
    public static void addLanguagesToPack(FabricDataGenerator.Pack pack) {
        pack.addProvider(ModENProvider::new);
    }
}
