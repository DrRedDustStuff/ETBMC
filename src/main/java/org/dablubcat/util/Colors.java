package org.dablubcat.util;

public class Colors {
    public static final String BLACK = "§0";
    public static final String BLUE = "§1";
    public static final String GREEN = "§2";
    public static final String CYAN = "§3";
    public static final String RED = "§4";
    public static final String MAGENTA = "§5";
    public static final String ORANGE = "§6";
    public static final String LIGHT_GRAY = "§7";
    public static final String GRAY = "§8";
    public static final String BABY_BLUE = "§9";


    public static String check(String color) {
        int c = Integer.getInteger(color.substring(1));
        if (color.charAt(0) != '§') return RED + "<INVALID COLOR>";
        if (c >= 0 && c < 10) return color;
        else return RED + "<INVALID COLOR>";
    }
}
