package com.azure.ultimatetitles;

import java.util.Locale;
import java.util.Map;

public final class Colors {
    private static final Map<String, Integer> NAMED = Map.ofEntries(
            Map.entry("black", 0x000000), Map.entry("dark_blue", 0x0000AA),
            Map.entry("dark_green", 0x00AA00), Map.entry("dark_aqua", 0x00AAAA),
            Map.entry("dark_red", 0xAA0000), Map.entry("dark_purple", 0xAA00AA),
            Map.entry("gold", 0xFFAA00), Map.entry("gray", 0xAAAAAA),
            Map.entry("dark_gray", 0x555555), Map.entry("blue", 0x5555FF),
            Map.entry("green", 0x55FF55), Map.entry("aqua", 0x55FFFF),
            Map.entry("red", 0xFF5555), Map.entry("light_purple", 0xFF55FF),
            Map.entry("yellow", 0xFFFF55), Map.entry("white", 0xFFFFFF),
            Map.entry("pink", 0xFF69B4), Map.entry("orange", 0xFF8C00),
            Map.entry("lime", 0x7CFC00), Map.entry("cyan", 0x00FFFF),
            Map.entry("purple", 0x8000FF), Map.entry("magenta", 0xFF00FF),
            Map.entry("turquoise", 0x40E0D0), Map.entry("coral", 0xFF7F50),
            Map.entry("crimson", 0xDC143C), Map.entry("navy", 0x000080),
            Map.entry("teal", 0x008080), Map.entry("lavender", 0xE6E6FA),
            Map.entry("salmon", 0xFA8072), Map.entry("hot_pink", 0xFF1493)
    );

    private Colors() {}

    public static int parse(String input) {
        String value = input.toLowerCase(Locale.ROOT).trim();
        if (NAMED.containsKey(value)) return NAMED.get(value);
        if (value.startsWith("#")) value = value.substring(1);
        if (value.matches("[0-9a-f]{6}")) return Integer.parseInt(value, 16);
        throw new IllegalArgumentException("Неизвестный цвет: " + input + ". Используй yellow или #FF5577.");
    }
}
