package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ParasolRainMixin {

    @Inject(method = "isBeingRainedOn", at = @At("HEAD"), cancellable = true)
    private void marionette$blockRain(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;

        if (!(entity instanceof PlayerEntity player)) {
            return;
        }

        boolean holdingParasol =
                player.getMainHandStack().isOf(ModItems.PARASOL)
                        || player.getOffHandStack().isOf(ModItems.PARASOL);

        if (holdingParasol) {
            cir.setReturnValue(false);
        }
    }
}