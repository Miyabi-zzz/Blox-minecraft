package com.don.devilfruits;

import com.don.devilfruits.content.FruitRegistry;
import com.don.devilfruits.net.Network;
import com.don.devilfruits.server.AbilityService;
import com.don.devilfruits.server.Commands;
import com.don.devilfruits.server.ModConfig;
import com.don.devilfruits.server.PlayerData;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class DonDevilFruits implements ModInitializer {
    public static final String MOD_ID = "dondevilfruits";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModConfig.load();
        PlayerData.init();
        FruitRegistry.init();
        Network.init();
        AbilityService.init();
        Commands.init();
    }
}
