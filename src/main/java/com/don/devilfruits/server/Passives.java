package com.don.devilfruits.server;

import com.don.devilfruits.content.Skills;
import com.don.devilfruits.core.FruitProgress;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

final class Passives {
    private static List<String> of(ServerPlayer p) {
        FruitProgress d = PlayerData.get(p);
        Skills.Kit kit = d.hasFruit() ? Skills.get(d.fruit()) : null;
        return kit == null ? List.of() : kit.passive();
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) apply(p);
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer p)) return true;
            List<String> list = of(p);
            if (list.contains("nofall") && source.is(DamageTypeTags.IS_FALL)) return false;
            if (list.contains("fireres") && source.is(DamageTypeTags.IS_FIRE)) return false;
            if (list.contains("noexplosion") && source.is(DamageTypeTags.IS_EXPLOSION)) return false;
            if (list.contains("nolightning") && source.is(DamageTypeTags.IS_LIGHTNING)) return false;
            if (list.contains("nofreeze") && source.is(DamageTypeTags.IS_FREEZING)) return false;
            boolean melee = source.getEntity() instanceof LivingEntity a && a == source.getDirectEntity();
            if (melee && list.contains("dodge") && p.getRandom().nextFloat() < 0.15f) return false;
            boolean counter = SkillEngine.COUNTER_UNTIL.getOrDefault(p.getUUID(), 0L) > PlayerData.now(p);
            if (melee && !source.is(DamageTypes.THORNS) && (counter || list.contains("thorns"))) {
                source.getEntity().hurt(p.damageSources().thorns(p), amount * (counter ? 0.8f : 0.2f));
            }
            return true;
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer p) || !of(p).contains("revive")
                    || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
            FruitProgress d = PlayerData.get(p);
            long now = PlayerData.now(p);
            if (d.cooldownLeft("revive", now) > 0) return true;
            d.cooldownEnd().put("revive", now + 20 * 600);
            p.setHealth(6);
            p.displayClientMessage(Component.translatable("msg.dondevilfruits.revived"), false);
            return false;
        });
    }

    private static void apply(ServerPlayer p) {
        FruitProgress d = PlayerData.get(p);
        if (!d.hasFruit() || p.isSpectator()) return;
        if (p.isInWater()) {
            give(p, MobEffects.WEAKNESS, 0);
            give(p, MobEffects.MOVEMENT_SLOWDOWN, 1);
            return;
        }
        int bonus = d.mastery(d.fruit()) >= 300 ? 1 : 0;   // nang cap noi tai
        for (String token : of(p)) {
            String[] t = token.split(" ");
            int amp = (t.length > 1 ? Integer.parseInt(t[1]) : 0) + bonus;
            switch (t[0]) {
                case "resist" -> give(p, MobEffects.DAMAGE_RESISTANCE, Math.min(amp, 2));
                case "speed" -> give(p, MobEffects.MOVEMENT_SPEED, amp);
                case "jump" -> give(p, MobEffects.JUMP, amp);
                case "strength" -> give(p, MobEffects.DAMAGE_BOOST, amp);
                case "regen" -> give(p, MobEffects.REGENERATION, bonus);
                case "nightvision" -> give(p, MobEffects.NIGHT_VISION, 0);
                case "night" -> { if (p.serverLevel().isNight()) give(p, MobEffects.DAMAGE_BOOST, amp); }
                case "poisonimmune" -> p.removeEffect(MobEffects.POISON);
                default -> { }
            }
        }
    }

    private static void give(ServerPlayer p, Holder<MobEffect> effect, int amp) {
        p.addEffect(new MobEffectInstance(effect, 300, amp, true, false, false));
    }
}
