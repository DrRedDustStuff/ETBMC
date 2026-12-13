package org.dablubcat.etb_mc.sound;

public class SoundSettings {
    private float volume = 1f;
    private float pitch = 1f;

    private SoundSettings() { }

    public static SoundSettings create() {
        return new SoundSettings();
    }
    public SoundSettings volume(float v) {
        this.volume = v;
        return this;
    }
    public SoundSettings pitch(float p) {
        this.pitch = p;
        return this;
    }

    public float v() {
        return this.volume;
    }
    public float p() {
        return this.pitch;
    }
}
