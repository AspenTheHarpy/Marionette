package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(
            method = "getStepHeight",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$modifyStepHeight(
            CallbackInfoReturnable<Float> cir
    ) {
        Entity entity = (Entity) (Object) this;

        if (entity instanceof LivingEntity living) {
            cir.setReturnValue(
                    PorcelainMaskAbilities.modifyStepHeight(
                            living,
                            cir.getReturnValue()
                    )
            );
        }
    }

    @Inject(
            method = "playStepSound",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$suppressFootsteps(
            BlockPos pos,
            BlockState state,
            CallbackInfo ci
    ) {
        Entity entity = (Entity) (Object) this;

        if (PorcelainMaskAbilities.suppressFootsteps(entity)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "emitGameEvent(Lnet/minecraft/world/event/GameEvent;Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$suppressVibrations(
            GameEvent event,
            Entity source,
            CallbackInfo ci
    ) {
        Entity entity = (Entity) (Object) this;

        if (PorcelainMaskAbilities.suppressVibration(entity, event)) {
            ci.cancel();
        }
    }
}