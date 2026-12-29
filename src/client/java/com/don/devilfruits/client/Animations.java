package com.don.devilfruits.client;

import com.don.devilfruits.core.Anim;
import com.don.devilfruits.net.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

public final class Animations {
    private record Playing(Anim anim, int start, int ticks) {}
    private static final Map<Integer, Playing> ACTIVE = new HashMap<>();

    static void start(Minecraft client, Network.Play packet) {
        if (client.level == null || packet.anim() < 0 || packet.anim() >= Anim.values().length) return;
        Entity entity = client.level.getEntity(packet.entityId());
        if (entity != null) {
            ACTIVE.put(entity.getId(), new Playing(Anim.values()[packet.anim()], entity.tickCount, packet.ticks()));
        }
    }

    static void clear() { ACTIVE.clear(); }

    /** Goi tu mixin sau khi vanilla da dat tu the. Model dung chung nen luon dat lai do dai tay. */
    public static void apply(PlayerModel<?> model, Entity entity, float age) {
        model.rightArm.yScale = model.leftArm.yScale = 1;
        model.rightSleeve.yScale = model.leftSleeve.yScale = 1;
        Playing playing = ACTIVE.get(entity.getId());
        if (playing == null) return;
        float t = age - playing.start();
        if (t < 0 || t >= playing.ticks()) return;
        float w = Anim.weight(t, playing.ticks());
        float[] p = playing.anim().pose(t, playing.ticks());
        blend(model.rightArm, w, p[Anim.RX], p[Anim.RY], p[Anim.RZ]);
        blend(model.leftArm, w, p[Anim.LX], p[Anim.LY], p[Anim.LZ]);
        if (p[Anim.RLEG] != 0 || p[Anim.LLEG] != 0) {
            blend(model.rightLeg, w, p[Anim.RLEG], 0, 0);
            blend(model.leftLeg, w, p[Anim.LLEG], 0, 0);
        }
        // xoay than: xoay ca vi tri khop vai theo de tay khong tach khoi nguoi
        float body = playing.anim() == Anim.SPIN ? p[Anim.BODY] : p[Anim.BODY] * w;
        float cos = (float) Math.cos(body), sin = (float) Math.sin(body);
        model.body.yRot = body;
        model.rightArm.x = -5 * cos;
        model.rightArm.z = 5 * sin;
        model.leftArm.x = 5 * cos;
        model.leftArm.z = -5 * sin;
        model.rightArm.yRot += body;
        model.leftArm.yRot += body;
        model.rightArm.yScale = model.rightSleeve.yScale = 1 + (p[Anim.STRETCH_SCALE] - 1) * w;
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
        model.jacket.copyFrom(model.body);
    }

    private static void blend(ModelPart part, float w, float x, float y, float z) {
        part.xRot += (x - part.xRot) * w;
        part.yRot += (y - part.yRot) * w;
        part.zRot += (z - part.zRot) * w;
    }
}
