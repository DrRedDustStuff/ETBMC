package org.dablubcat.etb_mc.util;

import net.minecraft.data.client.Model;
import net.minecraft.data.client.TextureKey;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

import java.util.Optional;

public class ModModels {
    public static final Model CUBE_BOTTOM = block("cube_bottom", TextureKey.SIDE, TextureKey.BOTTOM);


    private static Model block(String parent, TextureKey... requiredTextureKeys) {
        return new Model(Optional.of(ETBMC.getId("block/" + parent)), Optional.empty(), requiredTextureKeys);
    }
}
