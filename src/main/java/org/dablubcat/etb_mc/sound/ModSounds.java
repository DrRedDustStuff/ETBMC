package org.dablubcat.etb_mc.sound;

import net.minecraft.client.sound.Sound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.dablubcat.etb_mc.ETBMC;

public class ModSounds {
    public static final SoundEvent BACKROOMS_LIGHT_NOISE = registerSoundEvent("backrooms_light_noise");
    public static final SoundEvent BACKGROUND_NOISE = registerSoundEvent("background_noise");

    private static SoundEvent registerSoundEvent(String name) {
        Identifier id = ETBMC.getId(name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {
        ETBMC.LOGGER.info("Registering Mod Sounds");
    }
}
