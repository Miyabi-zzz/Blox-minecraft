package com.don.devilfruits.server;

import com.don.devilfruits.DonDevilFruits;
import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.core.Slot;
import com.don.devilfruits.net.Network;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerData {
    private static final Codec<FruitProgress> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("fruit").forGetter(FruitProgress::fruit),
            Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("mastery").forGetter(FruitProgress::masteryXp),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("cooldowns").forGetter(FruitProgress::cooldownEnd),
            Codec.INT.fieldOf("energy").forGetter(FruitProgress::energy),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("awakened", java.util.Map.of()).forGetter(FruitProgress::awakened)
    ).apply(i, FruitProgress::new));

    private static AttachmentType<FruitProgress> type;

    public static void init() {
        type = AttachmentRegistry.<FruitProgress>builder()
                .persistent(CODEC)
                .copyOnDeath()
                .initializer(FruitProgress::new)
                .buildAndRegister(DonDevilFruits.id("progress"));
    }

    public static FruitProgress get(ServerPlayer player) {
        return player.getAttachedOrCreate(type);
    }

    public static long now(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    public static void sync(ServerPlayer player) {
        FruitProgress d = get(player);
        int[] cooldowns = new int[Slot.values().length];
        for (Slot s : Slot.values()) cooldowns[s.ordinal()] = (int) d.cooldownLeft(d.fruit() + ":" + s, now(player));
        int mastery = d.hasFruit() ? d.mastery(d.fruit()) : 0;
        int xp = d.hasFruit() ? d.xpIntoLevel(d.fruit()) : 0;
        ServerPlayNetworking.send(player, new Network.Sync(d.fruit(), mastery, xp, d.energy(),
                ModConfig.get().maxEnergy, cooldowns, d.awakenedMask()));
    }
}
