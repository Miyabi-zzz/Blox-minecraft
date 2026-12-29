package com.don.devilfruits.net;

import com.don.devilfruits.DonDevilFruits;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class Network {
    public record Use(int slot) implements CustomPacketPayload {
        public static final Type<Use> TYPE = new Type<>(DonDevilFruits.id("use"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Use> CODEC = CustomPacketPayload.codec(
                (p, buf) -> buf.writeVarInt(p.slot), buf -> new Use(buf.readVarInt()));

        @Override
        public Type<Use> type() { return TYPE; }
    }

    public record Sync(String fruit, int mastery, int xp, int energy, int maxEnergy, int[] cooldowns, int awakened)
            implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(DonDevilFruits.id("sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = CustomPacketPayload.codec(
                (p, buf) -> {
                    buf.writeUtf(p.fruit);
                    buf.writeVarInt(p.mastery);
                    buf.writeVarInt(p.xp);
                    buf.writeVarInt(p.energy);
                    buf.writeVarInt(p.maxEnergy);
                    buf.writeVarIntArray(p.cooldowns);
                    buf.writeVarInt(p.awakened);
                },
                buf -> new Sync(buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarIntArray(8), buf.readVarInt()));

        @Override
        public Type<Sync> type() { return TYPE; }
    }

    public record Play(int entityId, int anim, int ticks) implements CustomPacketPayload {
        public static final Type<Play> TYPE = new Type<>(DonDevilFruits.id("anim"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = CustomPacketPayload.codec(
                (p, buf) -> {
                    buf.writeVarInt(p.entityId);
                    buf.writeVarInt(p.anim);
                    buf.writeVarInt(p.ticks);
                },
                buf -> new Play(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<Play> type() { return TYPE; }
    }

    public static void init() {
        PayloadTypeRegistry.playS2C().register(Play.TYPE, Play.CODEC);
        PayloadTypeRegistry.playC2S().register(Use.TYPE, Use.CODEC);
        PayloadTypeRegistry.playS2C().register(Sync.TYPE, Sync.CODEC);
    }
}
