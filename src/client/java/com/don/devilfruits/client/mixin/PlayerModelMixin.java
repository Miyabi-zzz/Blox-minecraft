package com.don.devilfruits.client.mixin;

import com.don.devilfruits.client.Animations;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void don$animate(LivingEntity entity, float limbSwing, float limbAmount, float age,
                             float headYaw, float headPitch, CallbackInfo ci) {
        Animations.apply((PlayerModel<?>) (Object) this, entity, age);
    }
}
