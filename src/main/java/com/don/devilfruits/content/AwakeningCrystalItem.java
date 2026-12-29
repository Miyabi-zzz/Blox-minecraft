package com.don.devilfruits.content;

import com.don.devilfruits.core.Slot;
import com.don.devilfruits.server.PlayerData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AwakeningCrystalItem extends Item {
    public AwakeningCrystalItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);
        Slot slot = PlayerData.get(sp).awakenNext();
        if (slot == null) {
            sp.displayClientMessage(Component.translatable("msg.dondevilfruits.awaken_fail"), true);
            return InteractionResultHolder.fail(stack);
        }
        stack.consume(1, sp);
        sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 0.8f);
        sp.displayClientMessage(Component.translatable("msg.dondevilfruits.awakened", slot.name()), false);
        PlayerData.sync(sp);
        return InteractionResultHolder.consume(stack);
    }
}
