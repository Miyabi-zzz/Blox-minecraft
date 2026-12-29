package com.don.devilfruits.server;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    public int maxEnergy = 100;
    public int regenPerSecond = 3;
    public int regenPerSecondInCombat = 1;
    public int combatSeconds = 8;
    public int masteryXpPerKill = 15;
    public float damageMultiplier = 1f;
    public int costZ = 12;
    public int costX = 18;
    public int costC = 25;
    public int costV = 45;
    public int costF = 10;

    private static ModConfig instance = new ModConfig();

    public static ModConfig get() { return instance; }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("dondevilfruits.json");
        var gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(file)) {
                ModConfig read = gson.fromJson(Files.readString(file), ModConfig.class);
                if (read != null) instance = read;
            } else {
                Files.writeString(file, gson.toJson(instance));
            }
        } catch (Exception e) {
            // file hong: giu mac dinh, khong ghi de file cua nguoi dung
            LoggerFactory.getLogger("dondevilfruits").error("Loi doc config, dung mac dinh", e);
        }
    }
}
