package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(
            method = "getOffGroundSpeed",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$modifyAirControl(
            CallbackInfoReturnable<Float> cir
    ) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (player.getAbilities().flying) {
            return;
        }

        cir.setReturnValue(
                PorcelainMaskAbilities.modifyAirControl(
                        player,
                        cir.getReturnValue()
                )
        );
    }
}