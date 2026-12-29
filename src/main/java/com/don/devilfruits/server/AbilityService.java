package com.don.devilfruits.server;

import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.core.Slot;
import com.don.devilfruits.net.Network;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server quyet dinh moi thu: client chi gui "toi bam o nao". */
public final class AbilityService {
    private static final Map<UUID, Long> COMBAT_UNTIL = new HashMap<>();

    public static void init() {
        SkillEngine.init();
        Passives.init();
        ServerPlayNetworking.registerGlobalReceiver(Network.Use.TYPE,
                (payload, context) -> use(context.player(), payload.slot()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> PlayerData.sync(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> COMBAT_UNTIL.remove(handler.getPlayer().getUUID()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> PlayerData.sync(newPlayer));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> PlayerData.sync(player));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            ModConfig cfg = ModConfig.get();
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                FruitProgress d = PlayerData.get(p);
                boolean fighting = COMBAT_UNTIL.getOrDefault(p.getUUID(), 0L) > PlayerData.now(p);
                int regen = fighting ? cfg.regenPerSecondInCombat : cfg.regenPerSecond;
                d.setEnergy(d.energy() + regen, cfg.maxEnergy);
                PlayerData.sync(p);
            }
        });
    }

    private static void use(ServerPlayer player, int index) {
        if (index < 0 || index >= Slot.values().length || !player.isAlive() || player.isSpectator()) return;
        Slot slot = Slot.values()[index];
        FruitProgress data = PlayerData.get(player);
        ModConfig cfg = ModConfig.get();

        if (player.isUnderWater()) {
            player.displayClientMessage(Component.translatable("msg.dondevilfruits.water"), true);
            return;
        }
        int[] costs = {cfg.costZ, cfg.costX, cfg.costC, cfg.costV, cfg.costF};
        int[] cooldowns = {60, 120, 200, 600, 80};
        int cost = costs[index];
        long now = PlayerData.now(player);
        FruitProgress.Result result = data.check(slot, now, cost);
        if (result != FruitProgress.Result.OK) {
            player.displayClientMessage(Component.translatable("msg.dondevilfruits." + result.name().toLowerCase(java.util.Locale.ROOT)), true);
            return;
        }
        data.spend(slot, now, cost, cooldowns[index]);
        COMBAT_UNTIL.put(player.getUUID(), now + cfg.combatSeconds * 20L);
        SkillEngine.cast(player, slot, (data.awakenedMask() & (1 << index)) != 0);
        PlayerData.sync(player);
    }
}
