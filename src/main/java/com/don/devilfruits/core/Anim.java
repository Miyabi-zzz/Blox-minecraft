package com.don.devilfruits.core;

/** Animation thi trien chieu, tinh bang toan thuan Java de kiem thu duoc. */
public enum Anim {
    PUNCH(12), FLURRY(24), STRETCH(16), SLASH(14), BEAM(20), RAISE(30), SLAM(30),
    SPIN(40), DASH(14), FLY(60), GUARD(30), ROAR(34), HEAL(30), BLINK(10);

    public final int ticks;

    Anim(int ticks) { this.ticks = ticks; }

    /** Chi so trong mang pose: tay phai xyz, tay trai xyz, than xoay Y, chan phai X, chan trai X, do dai tay. */
    public static final int RX = 0, RY = 1, RZ = 2, LX = 3, LY = 4, LZ = 5, BODY = 6, RLEG = 7, LLEG = 8, STRETCH_SCALE = 9;

    public static Anim pick(String fruit, String kind) {
        boolean elastic = fruit.equals("rubber") || fruit.equals("dough");
        if (fruit.equals("spin") && !kind.equals("glide")) return SPIN;
        return switch (kind) {
            case "bolt" -> elastic ? STRETCH : fruit.equals("blade") ? SLASH : PUNCH;
            case "fan", "chain" -> FLURRY;
            case "cone" -> fruit.equals("blade") || fruit.equals("tiger") || fruit.equals("trex") || fruit.equals("eagle") ? SLASH
                    : elastic ? FLURRY : BEAM;
            case "zone", "rain", "turret", "trap" -> RAISE;
            case "nova", "leap" -> SLAM;
            case "aura" -> SPIN;
            case "dash" -> DASH;
            case "glide" -> FLY;
            case "shield", "counter", "push" -> GUARD;
            case "heal" -> HEAL;
            case "blink" -> BLINK;
            default -> ROAR;
        };
    }

    /** Do tron vao/ra: 0 o dau va cuoi, 1 o giua. */
    public static float weight(float t, float length) {
        if (t <= 0 || t >= length) return 0;
        float w = Math.min(1, Math.min(t / 3f, (length - t) / 4f));
        return w * w * (3 - 2 * w);
    }

    /** t tinh bang tick ke tu luc bat dau, length la tong thoi gian. */
    public float[] pose(float t, float length) {
        float[] p = new float[10];
        p[STRETCH_SCALE] = 1;
        float u = Math.max(0, Math.min(1, t / length));
        float pi = (float) Math.PI;
        float wave = (float) Math.sin(t * 1.4f);
        float strike = (float) Math.sin(Math.min(1, u * 1.8f) * pi / 2);   // vung nhanh roi giu
        switch (this) {
            case PUNCH -> set(p, -0.4f - 1.2f * strike, -0.2f * strike, 0.1f, 0.6f * strike, 0, -0.2f, -0.45f * strike);
            case FLURRY -> set(p, -1.5f + 0.5f * wave, -0.1f, 0.15f, -1.5f - 0.5f * wave, 0.1f, -0.15f, 0.25f * wave);
            case STRETCH -> {
                set(p, -1.57f, 0, 0.05f, 0.5f, 0, -0.2f, -0.35f);
                p[STRETCH_SCALE] = 1 + 2.5f * (float) Math.sin(u * pi);
            }
            case SLASH -> set(p, -2.6f + 2.2f * strike, -0.9f + 1.8f * strike, 0.3f, 0.3f, 0, -0.4f, 0.7f - 1.4f * strike);
            case BEAM -> set(p, -1.57f, -0.35f, 0, -1.57f, 0.35f, 0, 0.03f * wave);
            case RAISE -> set(p, -2.9f, 0, 0.35f + 0.08f * wave, -2.9f, 0, -0.35f - 0.08f * wave, 0);
            case SLAM -> {
                float x = u < 0.45f ? -3.0f : -3.0f + 2.6f * Math.min(1, (u - 0.45f) / 0.2f);
                set(p, x, 0, 0.2f, x, 0, -0.2f, 0);
                p[RLEG] = -0.5f;
                p[LLEG] = 0.5f;
            }
            case SPIN -> set(p, 0, 0, 1.57f, 0, 0, -1.57f, t * 0.9f);
            case DASH -> {
                set(p, 1.3f, 0, 0.25f, 1.3f, 0, -0.25f, 0);
                p[RLEG] = 0.7f;
                p[LLEG] = -0.3f;
            }
            case FLY -> {
                set(p, 0.25f, 0, 1.25f + 0.25f * (float) Math.sin(t * 0.5f), 0.25f, 0, -1.25f - 0.25f * (float) Math.sin(t * 0.5f), 0);
                p[RLEG] = 0.35f;
                p[LLEG] = 0.2f;
            }
            case GUARD -> set(p, -1.3f, -0.75f, 0, -1.3f, 0.75f, 0, 0);
            case ROAR -> {
                set(p, -0.3f, 0, 1.6f + 0.12f * wave, -0.3f, 0, -1.6f - 0.12f * wave, 0.05f * wave);
                p[RLEG] = -0.25f;
                p[LLEG] = 0.25f;
            }
            case HEAL -> set(p, -1.0f - 0.9f * strike, -0.6f, 0, -1.0f - 0.9f * strike, 0.6f, 0, 0);
            case BLINK -> set(p, -1.7f, -0.9f, 0, -0.2f, 0, -0.5f, 0.5f);
        }
        return p;
    }

    private static void set(float[] p, float rx, float ry, float rz, float lx, float ly, float lz, float body) {
        p[RX] = rx; p[RY] = ry; p[RZ] = rz; p[LX] = lx; p[LY] = ly; p[LZ] = lz; p[BODY] = body;
    }
}
