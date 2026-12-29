package com.don.devilfruits.server;

import com.don.devilfruits.content.FruitRegistry;
import com.don.devilfruits.content.Skills;
import com.don.devilfruits.core.Anim;
import com.don.devilfruits.net.Network;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.don.devilfruits.core.Op;
import com.don.devilfruits.core.Slot;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Thuc thi cac thanh phan chieu. Khong pha block nao. */
public final class SkillEngine {
    private static final int MAX_TARGETS = 24;
    private static final int MAX_TASKS = 12;

    private interface Step { void run(Cast c, int age); }
    private record Task(Cast cast, int life, int[] age, Step step) {}
    private static final List<Task> TASKS = new ArrayList<>();
    private static final Map<UUID, Long> STUN_IMMUNE = new HashMap<>();
    static final Map<UUID, Long> COUNTER_UNTIL = new HashMap<>();

    private record Cast(ServerPlayer player, ServerLevel level, String fruit, double power, double size,
                        ParticleOptions dust, ParticleOptions accent) {
        boolean valid() {
            return player.isAlive() && !player.hasDisconnected() && player.serverLevel() == level
                    && PlayerData.get(player).fruit().equals(fruit);
        }
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // duyet ban sao vi chieu co the lam nguoi khac chet va sinh thay doi danh sach
            for (Task t : new ArrayList<>(TASKS)) {
                if (!t.cast.valid() || t.age[0] >= t.life) { TASKS.remove(t); continue; }
                t.step.run(t.cast, t.age[0]++);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TASKS.clear();
            STUN_IMMUNE.clear();
            COUNTER_UNTIL.clear();
        });
    }

    static void cast(ServerPlayer player, Slot slot, boolean awakened) {
        String fruit = PlayerData.get(player).fruit();
        Skills.Kit kit = Skills.get(fruit);
        int rgb = FruitRegistry.get(fruit).rgb();
        var color = new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f);
        Cast c = new Cast(player, player.serverLevel(), fruit,
                ModConfig.get().damageMultiplier * (awakened ? 1.25 : 1), awakened ? 1.3 : 1,
                new DustParticleOptions(color, awakened ? 1.8f : 1.2f), accent(fruit));
        animate(player, fruit, Op.parse(kit.skills().get(slot.ordinal()).ops()).get(0));
        c.level.playSound(null, player.blockPosition(), sound(fruit), SoundSource.PLAYERS, 0.8f, awakened ? 0.8f : 1.1f);
        ring(c, player.position().add(0, 0.1, 0), 1.2);
        for (Op op : Op.parse(kit.skills().get(slot.ordinal()).ops())) run(c, op);
        if (awakened) for (Op op : Op.parse(kit.awaken())) run(c, op);
    }

    private static void animate(ServerPlayer player, String fruit, Op op) {
        Anim anim = Anim.pick(fruit, op.kind());
        int ticks = anim == Anim.FLY ? (int) (op.num()[0] * 20) : anim.ticks;
        var packet = new Network.Play(player.getId(), anim.ordinal(), ticks);
        ServerPlayNetworking.send(player, packet);
        for (ServerPlayer viewer : PlayerLookup.tracking(player)) {
            if (viewer != player) ServerPlayNetworking.send(viewer, packet);
        }
    }

    private static void schedule(Cast c, int life, Step step) {
        if (TASKS.stream().filter(t -> t.cast.player == c.player).count() >= MAX_TASKS) return;
        TASKS.add(new Task(c, life, new int[1], step));
    }

    private static void run(Cast c, Op op) {
        double[] n = op.num();
        String status = op.word();
        ServerPlayer p = c.player;
        switch (op.kind()) {
            case "bolt" -> ray(c, p.getLookAngle(), n[0] * c.size, n[1], status);
            case "fan" -> {
                int count = (int) n[0];
                for (int i = 0; i < count; i++) {
                    float angle = (float) Math.toRadians((i - (count - 1) / 2.0) * 9);
                    ray(c, p.getLookAngle().yRot(angle), 18 * c.size, n[1], status);
                }
            }
            case "cone" -> {
                double range = n[0] * c.size;
                Vec3 look = p.getLookAngle();
                for (LivingEntity e : near(c, p.position(), range)) {
                    Vec3 to = e.getBoundingBox().getCenter().subtract(p.getEyePosition());
                    if (to.length() < 2 || to.normalize().dot(look) > 0.6) hit(c, e, n[1], status);
                }
                for (double d = 1; d < range; d += 1) {
                    Vec3 mid = p.getEyePosition().add(look.scale(d));
                    double spread = d * 0.3;
                    c.level.sendParticles(c.dust, mid.x, mid.y - 0.3, mid.z, 6, spread, spread / 3, spread, 0);
                    c.level.sendParticles(c.accent, mid.x, mid.y - 0.3, mid.z, 2, spread, spread / 3, spread, 0.02);
                }
            }
            case "nova" -> burst(c, op.atAim() ? aim(c, 24) : p.position(), n[0] * c.size, n[1], status);
            case "zone" -> {
                Vec3 at = aim(c, 24);
                double radius = n[0] * c.size;
                schedule(c, (int) n[2] * 20, (cast, age) -> {
                    if (age % 5 == 0) ring(cast, at.add(0, 0.2 + (age % 20) * 0.1, 0), radius);
                    if (age % 20 == 0) for (LivingEntity e : near(cast, at, radius)) hit(cast, e, n[1], status);
                });
            }
            case "aura" -> {
                double radius = n[0] * c.size;
                schedule(c, (int) n[2] * 20, (cast, age) -> {
                    Vec3 at = cast.player.position();
                    double a = age * 0.5;
                    cast.level.sendParticles(cast.dust, at.x + Math.cos(a) * radius, at.y + 1, at.z + Math.sin(a) * radius, 6, 0.2, 0.4, 0.2, 0);
                    cast.level.sendParticles(cast.accent, at.x - Math.cos(a) * radius, at.y + 0.5, at.z - Math.sin(a) * radius, 2, 0.2, 0.2, 0.2, 0.01);
                    if (age % 20 == 0) for (LivingEntity e : near(cast, at, radius)) hit(cast, e, n[1], status);
                });
            }
            case "rain" -> {
                Vec3 at = aim(c, 32);
                double radius = n[0] * c.size;
                int count = (int) n[1];
                ring(c, at, radius + 2);   // canh bao truoc khi roi
                schedule(c, 10 + count * 4, (cast, age) -> {
                    if (age < 10 || (age - 10) % 4 != 0) return;
                    Vec3 spot = at.add((cast.level.random.nextDouble() - 0.5) * 2 * radius, 0,
                            (cast.level.random.nextDouble() - 0.5) * 2 * radius);
                    for (double y = 0; y < 10; y += 0.7)
                        cast.level.sendParticles(cast.dust, spot.x, spot.y + y, spot.z, 2, 0.1, 0.1, 0.1, 0);
                    if (cast.fruit.equals("lightning")) {
                        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(cast.level);
                        if (bolt != null) {
                            bolt.moveTo(spot);
                            bolt.setVisualOnly(true);
                            cast.level.addFreshEntity(bolt);
                        }
                    }
                    burst(cast, spot, 2.5, n[2], status);
                });
            }
            case "chain" -> {
                List<LivingEntity> targets = near(c, p.position(), 16 * c.size);
                targets.removeIf(e -> !p.hasLineOfSight(e));
                targets.sort(Comparator.comparingDouble(p::distanceToSqr));
                Vec3 from = p.getEyePosition();
                for (LivingEntity e : targets.subList(0, Math.min((int) n[0], targets.size()))) {
                    Vec3 to = e.getBoundingBox().getCenter();
                    line(c, from, to);
                    hit(c, e, n[1], status);
                    from = to;
                }
            }
            case "turret" -> schedule(c, (int) (n[0] * 20), (cast, age) -> {
                Vec3 orb = cast.player.position().add(Math.cos(age * 0.15) * 1.6, 2.2, Math.sin(age * 0.15) * 1.6);
                cast.level.sendParticles(cast.dust, orb.x, orb.y, orb.z, 3, 0.1, 0.1, 0.1, 0);
                if (age % 20 != 10) return;
                near(cast, cast.player.position(), 12).stream()
                        .filter(e -> e instanceof Enemy && cast.player.hasLineOfSight(e))
                        .min(Comparator.comparingDouble(cast.player::distanceToSqr))
                        .ifPresent(e -> {
                            line(cast, orb, e.getBoundingBox().getCenter());
                            hit(cast, e, n[1], "none");
                        });
            });
            case "trap" -> {
                Vec3 at = aim(c, 20);
                double radius = n[0] * c.size;
                boolean[] done = {false};
                schedule(c, 400, (cast, age) -> {
                    if (done[0]) return;
                    if (age % 10 == 0) ring(cast, at.add(0, 0.1, 0), 0.6);
                    if (age > 10 && !near(cast, at, radius * 0.6).isEmpty()) {
                        done[0] = true;
                        burst(cast, at, radius, n[1], status);
                    }
                });
            }
            case "dash" -> {
                Vec3 look = p.getLookAngle();
                push(p, new Vec3(look.x * n[0], Math.max(-0.4, Math.min(0.6, look.y * n[0])) + 0.15, look.z * n[0]));
                List<LivingEntity> done = new ArrayList<>();
                schedule(c, 10, (cast, age) -> {
                    Vec3 at = cast.player.position();
                    cast.level.sendParticles(cast.dust, at.x, at.y + 1, at.z, 8, 0.3, 0.5, 0.3, 0);
                    cast.player.fallDistance = 0;
                    if (n[1] > 0) for (LivingEntity e : near(cast, at, 2)) {
                        if (!done.contains(e)) { done.add(e); hit(cast, e, n[1], status); }
                    }
                });
            }
            case "leap" -> {
                Vec3 look = p.getLookAngle();
                push(p, new Vec3(look.x * n[0] * 0.6, n[0], look.z * n[0] * 0.6));
                boolean[] landed = {false};
                schedule(c, 100, (cast, age) -> {
                    if (landed[0]) return;
                    cast.player.fallDistance = 0;
                    if (age > 6 && (cast.player.onGround() || cast.player.isInWater())) {
                        landed[0] = true;
                        burst(cast, cast.player.position(), n[1] * cast.size, n[2], status);
                    }
                });
            }
            case "blink" -> blink(c, n[0] * c.size);
            case "glide" -> schedule(c, (int) (n[0] * 20 * c.size), (cast, age) -> {
                Vec3 look = cast.player.getLookAngle();
                push(cast.player, cast.player.isShiftKeyDown() ? new Vec3(0, -0.3, 0) : look.scale(0.75).add(0, 0.05, 0));
                cast.player.fallDistance = 0;
                Vec3 at = cast.player.position();
                cast.level.sendParticles(cast.dust, at.x, at.y + 0.5, at.z, 4, 0.3, 0.2, 0.3, 0);
            });
            case "pull", "push" -> {
                boolean pull = op.kind().equals("pull");
                Vec3 center = op.atAim() ? aim(c, 24) : p.position();
                ring(c, center.add(0, 0.5, 0), n[0] * c.size);
                for (LivingEntity e : near(c, center, n[0] * c.size)) {
                    Vec3 dir = pull ? center.subtract(e.position()) : e.position().subtract(p.position());
                    Vec3 v = dir.normalize().scale(pull ? Math.min(1.4, dir.length() * 0.2) : 1.4);
                    push(e, new Vec3(v.x, 0.35, v.z));
                    if (n[1] > 0) hit(c, e, n[1], status);
                }
            }
            case "heal" -> {
                p.heal((float) n[0]);
                for (ServerPlayer ally : c.level.players()) {
                    if (ally != p && ally.isAlliedTo(p) && ally.distanceTo(p) <= n[1]) ally.heal((float) n[0]);
                }
                c.level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 2, p.getZ(), 8, 0.6, 0.3, 0.6, 0);
            }
            case "shield" -> {
                int amp = Math.max(0, (int) Math.ceil(n[0] / 4) - 1);
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, (int) n[1] * 20, amp));
            }
            case "buff" -> p.addEffect(new MobEffectInstance(effect(status), (int) n[1] * 20, (int) n[0]));
            case "counter" -> COUNTER_UNTIL.put(p.getUUID(), PlayerData.now(p) + (long) n[0] * 20);
            default -> throw new IllegalStateException("Thanh phan chieu la: " + op.kind());
        }
    }

    private static Holder<MobEffect> effect(String name) {
        return switch (name) {
            case "speed" -> MobEffects.MOVEMENT_SPEED;
            case "strength" -> MobEffects.DAMAGE_BOOST;
            case "resist" -> MobEffects.DAMAGE_RESISTANCE;
            case "jump" -> MobEffects.JUMP;
            case "regen" -> MobEffects.REGENERATION;
            case "invis" -> MobEffects.INVISIBILITY;
            case "slowfall" -> MobEffects.SLOW_FALLING;
            case "levitate" -> MobEffects.LEVITATION;
            case "fireres" -> MobEffects.FIRE_RESISTANCE;
            default -> throw new IllegalStateException("Hieu ung la: " + name);
        };
    }

    private static boolean canTarget(ServerPlayer p, LivingEntity e) {
        if (e == p || !e.isAlive() || e.isSpectator() || e instanceof ArmorStand || e.isAlliedTo(p)) return false;
        if (e instanceof OwnableEntity pet && p.getUUID().equals(pet.getOwnerUUID())) return false;
        return !(e instanceof Player other) || (!other.isCreative() && p.canHarmPlayer(other));
    }

    private static List<LivingEntity> near(Cast c, Vec3 at, double radius) {
        List<LivingEntity> list = new ArrayList<>(c.level.getEntitiesOfClass(LivingEntity.class,
                new AABB(at, at).inflate(radius), e -> canTarget(c.player, e) && e.position().distanceTo(at) <= radius + 0.5));
        return list.size() > MAX_TARGETS ? new ArrayList<>(list.subList(0, MAX_TARGETS)) : list;
    }

    private static void hit(Cast c, LivingEntity e, double damage, String status) {
        e.invulnerableTime = 0;
        if (damage > 0 && !e.hurt(c.player.damageSources().playerAttack(c.player), (float) (damage * c.power))) return;
        switch (status) {
            case "burn" -> e.igniteForSeconds(4);
            case "slow" -> add(e, MobEffects.MOVEMENT_SLOWDOWN, 80, 2);
            case "poison" -> add(e, MobEffects.POISON, 100, 1);
            case "wither" -> add(e, MobEffects.WITHER, 80, 0);
            case "weak" -> add(e, MobEffects.WEAKNESS, 120, 0);
            case "blind" -> add(e, MobEffects.BLINDNESS, 60, 0);
            case "glow" -> add(e, MobEffects.GLOWING, 200, 0);
            case "lift" -> push(e, new Vec3(0, 0.8, 0));
            case "freeze" -> {
                add(e, MobEffects.MOVEMENT_SLOWDOWN, 60, 5);
                e.setTicksFrozen(e.getTicksRequiredToFreeze() + 100);
            }
            case "stun" -> {
                long now = PlayerData.now(c.player);
                if (e instanceof Player && STUN_IMMUNE.getOrDefault(e.getUUID(), 0L) > now) return;
                if (e instanceof Player) STUN_IMMUNE.put(e.getUUID(), now + 200);
                add(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 6);
                add(e, MobEffects.WEAKNESS, 30, 2);
            }
            default -> { }
        }
        if (damage > 0 && e.isDeadOrDying() && e instanceof Enemy) {
            PlayerData.get(c.player).addXp(c.fruit, ModConfig.get().masteryXpPerKill);
        }
    }

    private static void add(LivingEntity e, Holder<MobEffect> effect, int ticks, int amp) {
        e.addEffect(new MobEffectInstance(effect, ticks, amp));
    }

    private static void push(LivingEntity e, Vec3 velocity) {
        e.setDeltaMovement(velocity);
        e.hurtMarked = true;
    }

    private static Vec3 aim(Cast c, double range) {
        Vec3 start = c.player.getEyePosition();
        Vec3 end = start.add(c.player.getLookAngle().scale(range));
        HitResult hit = c.level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, c.player));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
    }

    private static void ray(Cast c, Vec3 dir, double range, double damage, String status) {
        Vec3 start = c.player.getEyePosition();
        Vec3 end = start.add(dir.scale(range));
        HitResult wall = c.level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, c.player));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        LivingEntity target = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity e : c.level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1),
                e -> canTarget(c.player, e))) {
            var clip = e.getBoundingBox().inflate(0.3).clip(start, end);
            if (clip.isPresent() && clip.get().distanceToSqr(start) < best) {
                best = clip.get().distanceToSqr(start);
                target = e;
            }
        }
        line(c, start.add(dir), target != null ? start.add(dir.scale(Math.sqrt(best))) : end);
        if (target != null) hit(c, target, damage, status);
    }

    private static void line(Cast c, Vec3 from, Vec3 to) {
        Vec3 step = to.subtract(from);
        int count = (int) Math.min(80, step.length() * 2);
        for (int i = 0; i <= count; i++) {
            Vec3 at = from.add(step.scale(i / (double) Math.max(1, count)));
            c.level.sendParticles(c.dust, at.x, at.y - 0.15, at.z, 2, 0.06, 0.06, 0.06, 0);
            if (i % 4 == 0) c.level.sendParticles(c.accent, at.x, at.y - 0.15, at.z, 1, 0.1, 0.1, 0.1, 0.01);
        }
    }

    private static void ring(Cast c, Vec3 at, double radius) {
        int count = (int) Math.min(48, 8 + radius * 5);
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            c.level.sendParticles(c.dust, at.x + Math.cos(a) * radius, at.y, at.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static void burst(Cast c, Vec3 at, double radius, double damage, String status) {
        ring(c, at.add(0, 0.2, 0), radius);
        ring(c, at.add(0, 0.6, 0), radius * 0.6);
        c.level.sendParticles(c.accent, at.x, at.y + 0.8, at.z, 30, radius / 3, 0.5, radius / 3, 0.08);
        c.level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
        for (LivingEntity e : near(c, at, radius)) hit(c, e, damage, status);
    }

    /** Lui dan tu diem ngam cho toi cho du trong, trong world border. */
    private static void blink(Cast c, double range) {
        ServerPlayer p = c.player;
        Vec3 delta = aim(c, range).subtract(p.getEyePosition());
        for (double d = delta.length(); d >= 1; d -= 0.5) {
            Vec3 to = p.position().add(delta.normalize().scale(d));
            AABB box = p.getBoundingBox().move(to.subtract(p.position()));
            if (c.level.noCollision(p, box) && c.level.getWorldBorder().isWithinBounds(box)
                    && to.y > c.level.getMinBuildHeight()) {
                ring(c, p.position().add(0, 1, 0), 0.8);
                p.teleportTo(to.x, to.y, to.z);
                p.fallDistance = 0;
                ring(c, to.add(0, 1, 0), 0.8);
                return;
            }
        }
    }

    private static ParticleOptions accent(String fruit) {
        return switch (fruit) {
            case "flame", "magma", "phoenix", "dragon" -> ParticleTypes.FLAME;
            case "kitsune", "spirit", "ghost" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "ice", "blizzard", "yeti" -> ParticleTypes.SNOWFLAKE;
            case "lightning", "magnet" -> ParticleTypes.ELECTRIC_SPARK;
            case "smoke", "gas", "sand" -> ParticleTypes.CLOUD;
            case "dark", "shadow", "portal", "gravity" -> ParticleTypes.PORTAL;
            case "light", "buddha", "creation" -> ParticleTypes.END_ROD;
            case "venom" -> ParticleTypes.WITCH;
            case "love" -> ParticleTypes.HEART;
            case "sound" -> ParticleTypes.NOTE;
            default -> ParticleTypes.CRIT;
        };
    }

    private static SoundEvent sound(String fruit) {
        return switch (fruit) {
            case "flame", "magma", "phoenix", "rocket" -> SoundEvents.BLAZE_SHOOT;
            case "ice", "blizzard", "diamond", "yeti" -> SoundEvents.GLASS_BREAK;
            case "lightning" -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case "portal", "control", "dark", "shadow" -> SoundEvents.ENDERMAN_TELEPORT;
            case "sound" -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case "quake", "gravity" -> SoundEvents.WARDEN_SONIC_BOOM;
            case "dragon", "trex", "tiger", "mammoth" -> SoundEvents.RAVAGER_ROAR;
            case "spring", "rubber", "dough" -> SoundEvents.SLIME_JUMP;
            case "bomb" -> SoundEvents.FIRECHARGE_USE;
            case "blade", "eagle", "spin" -> SoundEvents.PLAYER_ATTACK_SWEEP;
            default -> SoundEvents.EVOKER_CAST_SPELL;
        };
    }
}
