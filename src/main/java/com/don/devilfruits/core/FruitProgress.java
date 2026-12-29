package com.don.devilfruits.core;

import java.util.HashMap;
import java.util.Map;

/** Du lieu trai cua mot nguoi choi: trai dang dung, mastery rieng tung trai, energy, cooldown. */
public final class FruitProgress {
    public static final int MAX_MASTERY = 600;

    private String fruit;
    private final Map<String, Integer> masteryXp;
    private final Map<String, Long> cooldownEnd;
    private int energy;
    private final Map<String, Integer> awakened = new HashMap<>();

    public FruitProgress() { this("", Map.of(), Map.of(), 100); }

    public FruitProgress(String fruit, Map<String, Integer> xp, Map<String, Long> cooldowns, int energy) {
        this.fruit = fruit;
        this.masteryXp = new HashMap<>(xp);
        this.cooldownEnd = new HashMap<>(cooldowns);
        this.energy = Math.max(0, energy);
    }

    public FruitProgress(String fruit, Map<String, Integer> xp, Map<String, Long> cooldowns, int energy,
                         Map<String, Integer> awakened) {
        this(fruit, xp, cooldowns, energy);
        this.awakened.putAll(awakened);
    }

    public Map<String, Integer> awakened() { return awakened; }
    public int awakenedMask() { return awakened.getOrDefault(fruit, 0); }

    /** Thuc tinh chieu ke tiep (Z den F); tra ve null neu chua du dieu kien. */
    public Slot awakenNext() {
        if (!hasFruit() || mastery(fruit) < 500) return null;
        for (Slot s : Slot.values()) {
            if ((awakenedMask() & (1 << s.ordinal())) == 0) {
                awakened.put(fruit, awakenedMask() | (1 << s.ordinal()));
                return s;
            }
        }
        return null;
    }

    public String fruit() { return fruit; }
    public boolean hasFruit() { return !fruit.isEmpty(); }
    public void setFruit(String id) { fruit = id; }
    public int energy() { return energy; }
    public Map<String, Integer> masteryXp() { return masteryXp; }
    public Map<String, Long> cooldownEnd() { return cooldownEnd; }

    public static int xpForNext(int level) { return 10 + level * 2; }

    public static int totalXpFor(int level) {
        int total = 0;
        for (int l = 1; l < level; l++) total += xpForNext(l);
        return total;
    }

    public int mastery(String id) {
        int rest = masteryXp.getOrDefault(id, 0);
        int level = 1;
        while (level < MAX_MASTERY && rest >= xpForNext(level)) rest -= xpForNext(level++);
        return level;
    }

    public int xpIntoLevel(String id) {
        return masteryXp.getOrDefault(id, 0) - totalXpFor(mastery(id));
    }

    public void addXp(String id, int amount) {
        if (amount <= 0) return;
        long sum = (long) masteryXp.getOrDefault(id, 0) + amount;
        masteryXp.put(id, (int) Math.min(sum, totalXpFor(MAX_MASTERY)));
    }

    public void setMastery(String id, int level) {
        masteryXp.put(id, totalXpFor(Math.max(1, Math.min(level, MAX_MASTERY))));
    }

    public void setEnergy(int value, int max) { energy = Math.max(0, Math.min(value, max)); }

    public long cooldownLeft(String key, long now) {
        return Math.max(0, cooldownEnd.getOrDefault(key, 0L) - now);
    }

    public enum Result { OK, NO_FRUIT, LOCKED, COOLDOWN, NO_ENERGY }

    public Result check(Slot slot, long now, int cost) {
        if (!hasFruit()) return Result.NO_FRUIT;
        if (mastery(fruit) < slot.requiredMastery) return Result.LOCKED;
        if (cooldownLeft(fruit + ":" + slot, now) > 0) return Result.COOLDOWN;
        if (energy < cost) return Result.NO_ENERGY;
        return Result.OK;
    }

    /** Chi goi sau khi check() tra ve OK. */
    public void spend(Slot slot, long now, int cost, int cooldownTicks) {
        energy -= cost;
        cooldownEnd.put(fruit + ":" + slot, now + cooldownTicks);
    }
}
