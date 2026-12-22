package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import com.aspen.harpy.marionette.item.custom.CurtainCallItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(
            method = "getJumpVelocity",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$modifyJumpVelocity(
            CallbackInfoReturnable<Float> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        cir.setReturnValue(
                PorcelainMaskAbilities.modifyJumpVelocity(
                        entity,
                        cir.getReturnValue()
                )
        );
    }

    @Inject(
            method = "getAttackDistanceScalingFactor",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$modifyDetectionRange(
            Entity observer,
            CallbackInfoReturnable<Double> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        cir.setReturnValue(
                PorcelainMaskAbilities.modifyDetectionRange(
                        entity,
                        observer,
                        cir.getReturnValue()
                )
        );
    }

    @Inject(
            method = "handleFallDamage",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$preventFallDamage(
            float fallDistance,
            float damageMultiplier,
            DamageSource damageSource,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (PorcelainMaskAbilities.preventFallDamage(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "blockedByShield",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$disableVanillaSwordBlocking(
            DamageSource source,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (CurtainCallItem.isBlocking(entity)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(
            method = "damage",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float marionette$modifyDamage(
            float amount,
            DamageSource source
    ) {
        LivingEntity entity = (LivingEntity) (Object) this;

        amount = PorcelainMaskAbilities.modifyDamage(
                entity,
                source,
                amount
        );

        return CurtainCallItem.modifyIncomingDamage(
                entity,
                source,
                amount
        );
    }
}