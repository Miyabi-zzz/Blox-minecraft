package com.don.devilfruits.client;

import com.don.devilfruits.content.FruitDefinition;
import com.don.devilfruits.content.FruitRegistry;
import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.core.Slot;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class Hud {
    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        var d = ClientState.data;
        if (mc.options.hideGui || d == null) return;
        FruitDefinition fruit = FruitRegistry.get(d.fruit());
        if (fruit == null) return;

        int w = 176;
        int x = g.guiWidth() - w - 6;
        int y = g.guiHeight() / 2 - 60;
        g.fill(x - 4, y - 4, x + w + 2, y + (ClientState.combat ? 112 : 40), 0x90101018);
        g.fill(x - 4, y - 4, x - 2, y + (ClientState.combat ? 112 : 40), fruit.rgb());
        g.drawString(mc.font, Component.translatable("item.dondevilfruits." + fruit.id() + "_fruit"), x, y, fruit.rgb());
        g.drawString(mc.font, "Mastery " + d.mastery() + "  " + d.xp() + "/" + FruitProgress.xpForNext(d.mastery()), x, y + 11, 0xFFDDDDDD);
        g.fill(x, y + 23, x + w - 4, y + 31, 0xFF303040);
        g.fill(x, y + 23, x + (w - 4) * d.energy() / Math.max(1, d.maxEnergy()), y + 31, 0xFF29B6F6);
        g.drawCenteredString(mc.font, d.energy() + "/" + d.maxEnergy(), x + (w - 4) / 2, y + 23, 0xFFFFFFFF);
        if (!ClientState.combat) return;

        for (Slot s : Slot.values()) {
            int row = y + 37 + s.ordinal() * 15;
            boolean locked = d.mastery() < s.requiredMastery;
            String key = KeyBindingHelper.getBoundKeyOf(Keys.SKILLS[s.ordinal()]).getDisplayName().getString();
            int cd = ClientState.cooldowns[s.ordinal()];
            Component state = locked ? Component.translatable("hud.dondevilfruits.locked", s.requiredMastery)
                    : cd > 0 ? Component.literal(String.format("%.1fs", cd / 20f))
                    : Component.literal("✔");
            g.fill(x, row - 2, x + w - 4, row + 10, 0x60000000);
            g.drawString(mc.font, "[" + key + "]", x + 2, row, locked ? 0xFF777777 : 0xFFFFFFFF);
            boolean awake = (d.awakened() & (1 << s.ordinal())) != 0;
            var name = Component.translatable("skill.dondevilfruits." + fruit.id() + "." + s.name().toLowerCase(java.util.Locale.ROOT));
            g.drawString(mc.font, awake ? Component.literal("★ ").append(name) : name, x + 24, row, awake ? 0xFFFFD54F : 0xFFDDDDDD);
            g.drawString(mc.font, state, x + w - 6 - mc.font.width(state), row, locked ? 0xFF888888 : cd > 0 ? 0xFFFFB74D : 0xFF81C784);
        }
    }
}
