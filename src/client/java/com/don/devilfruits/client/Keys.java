package com.don.devilfruits.client;

import com.don.devilfruits.client.mixin.KeyMappingAccessor;
import com.don.devilfruits.core.Slot;
import com.don.devilfruits.net.Network;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Phim chieu trung phim vanilla (F, X, C). Vanilla luon giu quyen "so huu" phim; mod doc trang thai phim truc tiep
 * va chi nuot lan bam cua vanilla khi dang bat che do chien dau.
 */
final class Keys {
    static final KeyMapping[] SKILLS = new KeyMapping[Slot.values().length];
    private static KeyMapping toggle;
    private static final boolean[] wasDown = new boolean[6];

    static void init() {
        int[] defaults = {GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X, GLFW.GLFW_KEY_C, GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_F};
        for (Slot s : Slot.values()) {
            SKILLS[s.ordinal()] = register("skill_" + s.name().toLowerCase(java.util.Locale.ROOT), defaults[s.ordinal()]);
        }
        toggle = register("toggle", GLFW.GLFW_KEY_R);
        ClientTickEvents.START_CLIENT_TICK.register(Keys::tick);
    }

    private static KeyMapping register(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.dondevilfruits." + name,
                InputConstants.Type.KEYSYM, key, "key.categories.dondevilfruits"));
    }

    private static boolean isOurs(KeyMapping m) {
        if (m == toggle) return true;
        for (KeyMapping s : SKILLS) if (s == m) return true;
        return false;
    }

    private static void tick(Minecraft client) {
        if (client.player == null) return;
        for (KeyMapping vanilla : client.options.keyMappings) {
            if (isOurs(vanilla) || vanilla.isUnbound()) continue;
            InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(vanilla);
            for (int i = 0; i <= SKILLS.length; i++) {
                KeyMapping ours = i == SKILLS.length ? toggle : SKILLS[i];
                if (!key.equals(KeyBindingHelper.getBoundKeyOf(ours))) continue;
                KeyMappingAccessor.don$map().put(key, vanilla);
                if (ClientState.combat && ours != toggle) while (vanilla.consumeClick()) { }
            }
        }
        if (pressed(client, toggle, 5)) {
            ClientState.combat = !ClientState.combat;
            client.player.displayClientMessage(Component.translatable(
                    ClientState.combat ? "msg.dondevilfruits.combat_on" : "msg.dondevilfruits.combat_off"), true);
        }
        for (int i = 0; i < SKILLS.length; i++) {
            if (pressed(client, SKILLS[i], i) && ClientState.combat) ClientPlayNetworking.send(new Network.Use(i));
        }
    }

    private static boolean pressed(Minecraft client, KeyMapping mapping, int index) {
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(mapping);
        long window = client.getWindow().getWindow();
        boolean down = false;
        if (!mapping.isUnbound()) {
            down = key.getType() == InputConstants.Type.MOUSE
                    ? GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS
                    : InputConstants.isKeyDown(window, key.getValue());
        }
        boolean result = down && !wasDown[index] && client.screen == null;
        wasDown[index] = down;
        return result;
    }
}
