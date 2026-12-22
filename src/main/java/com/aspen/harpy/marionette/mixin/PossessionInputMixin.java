package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class PossessionInputMixin extends Input {

    @Inject(
            method = "tick(ZF)V",
            at = @At("TAIL")
    )
    private void marionette$disableBodyMovement(
            boolean slowDown,
            float slowDownFactor,
            CallbackInfo ci
    ) {

        if (!PossessionClient.isPossessing()) {
            return;
        }

        this.movementForward = 0;
        this.movementSideways = 0;

        this.pressingForward = false;
        this.pressingBack = false;
        this.pressingLeft = false;
        this.pressingRight = false;

        this.jumping = false;
        this.sneaking = false;
    }
}