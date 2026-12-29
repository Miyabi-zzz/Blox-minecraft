package com.don.devilfruits.content;

import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.server.PlayerData;
import net.minecraft.core.particles.ParticleTypes;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FruitItem extends Item {
    private record Pending(String fruit, long until) {}
    private static final Map<UUID, Pending> CONFIRM = new HashMap<>();

    private final FruitDefinition def;

    public FruitItem(FruitDefinition def, Properties properties) {
        super(properties);
        this.def = def;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);

        FruitProgress data = PlayerData.get(sp);
        if (data.fruit().equals(def.id())) {
            sp.displayClientMessage(Component.translatable("msg.dondevilfruits.already"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (data.hasFruit()) {
            long now = level.getGameTime();
            Pending p = CONFIRM.get(sp.getUUID());
            // cho 10 tick de giu chuot phai khong tu xac nhan
            boolean confirmed = sp.isShiftKeyDown() && p != null && p.fruit().equals(def.id()) && now <= p.until();
            if (!confirmed) {
                CONFIRM.put(sp.getUUID(), new Pending(def.id(), now + 200));
                sp.displayClientMessage(Component.translatable("msg.dondevilfruits.confirm"), true);
                return InteractionResultHolder.fail(stack);
            }
        }
        CONFIRM.remove(sp.getUUID());
        data.setFruit(def.id());
        stack.consume(1, sp);
        sp.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1, sp.getZ(), 60, 0.4, 0.8, 0.4, 0.2);
        sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
        sp.displayClientMessage(Component.translatable("msg.dondevilfruits.eaten", getName(stack)), false);
        PlayerData.sync(sp);
        return InteractionResultHolder.consume(stack);
    }
}
