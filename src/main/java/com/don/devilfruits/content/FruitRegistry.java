package com.don.devilfruits.content;

import com.don.devilfruits.DonDevilFruits;
import com.google.gson.Gson;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FruitRegistry {
    private static final Map<String, FruitDefinition> FRUITS = new LinkedHashMap<>();
    private static final List<Item> ITEMS = new ArrayList<>();

    public static FruitDefinition get(String id) { return FRUITS.get(id); }
    public static Map<String, FruitDefinition> all() { return Collections.unmodifiableMap(FRUITS); }

    public static void init() {
        try (var in = FruitRegistry.class.getResourceAsStream("/fruits.json");
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            for (FruitDefinition def : new Gson().fromJson(reader, FruitDefinition[].class)) {
                FRUITS.put(def.id(), def);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Khong doc duoc fruits.json", e);
        }
        for (FruitDefinition def : FRUITS.values()) {
            Rarity rarity = switch (def.rarity()) {
                case "common" -> Rarity.COMMON;
                case "uncommon" -> Rarity.UNCOMMON;
                case "rare" -> Rarity.RARE;
                default -> Rarity.EPIC;
            };
            Item item = new FruitItem(def, new Item.Properties().stacksTo(1).rarity(rarity));
            ITEMS.add(Registry.register(BuiltInRegistries.ITEM, DonDevilFruits.id(def.id() + "_fruit"), item));
        }
        Item crystal = new AwakeningCrystalItem(new Item.Properties().rarity(Rarity.EPIC));
        ITEMS.add(Registry.register(BuiltInRegistries.ITEM, DonDevilFruits.id("awakening_crystal"), crystal));
        Skills.load();
        CreativeModeTab tab = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.dondevilfruits"))
                .icon(() -> new ItemStack(ITEMS.get(0)))
                .displayItems((params, output) -> ITEMS.forEach(output::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DonDevilFruits.id("fruits"), tab);
    }
}
