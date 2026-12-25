package client;

import net.minecraft.client.MinecraftClient;

/** Every button in the menu. "anywhere" modules also work on servers. */
public enum Module {
    AUTO_TOTEM("Auto Totem", "Combat"),

    TOGGLE_SPRINT("Toggle Sprint", "Movement", true),
    AUTO_WALK("Auto Walk", "Movement"),

    CROSSHAIR("Crosshair", "Visual", true),
    ZOOM("Zoom", "Visual", true),
    FULLBRIGHT("Fullbright", "Visual", true),
    CUSTOM_FOV("Custom FOV", "Visual", true),
    ITEM_OUTLINER("Item Outliner", "Visual"),

    WEATHER_NOTIFIER("Weather Notifier", "World", true),
    HOLE_ESP("HoleESP", "World"),
    SPAWNER_BEAM("SpawnerBeam", "World"),
    PLAYER_ESP("PlayerESP", "World"),
    MOB_ESP("MobESP", "World"),
    BLOCK_ESP("BlockESP", "World"),
    STORAGE_ESP("StorageESP", "World"),

    AUTO_TOOL("Auto Tool", "Utility"),
    COORD_SNAPPER("Coord Snapper", "Utility", true),

    AIR_JUMP("Air Jump", "Anti-Cheat Off"),
    HIGH_JUMP("High Jump", "Anti-Cheat Off"),
    LONG_JUMP("Long Jump", "Anti-Cheat Off"),
    ELYTRA_FLY("Elytra Fly", "Anti-Cheat Off"),
    FAST_CLIMB("Fast Climb", "Anti-Cheat Off"),
    SPIDER("Spider", "Anti-Cheat Off"),
    WATER_SPEED("Water Speed", "Anti-Cheat Off"),
    MOVEMENT_SPEED("Movement Speed", "Anti-Cheat Off"),
    JESUS("Jesus", "Anti-Cheat Off"),
    FLIGHT("Flight", "Anti-Cheat Off"),
    STEP("Step", "Anti-Cheat Off"),
    NO_FALL("No Fall", "Anti-Cheat Off"),
    BOAT_FLY("BoatFly", "Anti-Cheat Off");

    public final String label;
    public final String category;
    public final boolean anywhere;
    public boolean on;

    Module(String label, String category) { this(label, category, false); }

    Module(String label, String category, boolean anywhere) {
        this.label = label;
        this.category = category;
        this.anywhere = anywhere;
    }

    /** True when switched on and allowed in the current world. */
    public boolean active(MinecraftClient mc) {
        return on && (anywhere || mc.isInSingleplayer());
    }
}
