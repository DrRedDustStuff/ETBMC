package org.dablubcat.util;

public class TimeTick {
    private int ticks = 0;
    private int miliseconds = 0;
    private int seconds = 0;
    private int minutes = 0;
    private int hours = 0;

    private TimeTick() {}

    public static TimeTick create() {
        return new TimeTick();
    }

    public TimeTick ticks(int t) {
        this.ticks = t;
        return this;
    }
    public TimeTick milliseconds(int ms) {
        this.miliseconds = ms;
        return this;
    }
    public TimeTick seconds(int s) {
        this.seconds = s;
        return this;
    }
    public TimeTick minutes(int m) {
        this.minutes = m;
        return this;
    }
    public TimeTick hours(int h) {
        this.hours = h;
        return this;
    }

    public int get() {
        return ((this.hours * 3600) + (this.minutes * 60) + this.seconds) * 20 + Math.round(this.miliseconds * 0.02f) + this.ticks;
    }
}
