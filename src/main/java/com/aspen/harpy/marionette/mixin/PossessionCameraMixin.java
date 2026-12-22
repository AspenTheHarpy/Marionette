package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class PossessionCameraMixin {

    @Inject(
            method = "update",
            at = @At("HEAD")
    )
    private void marionette$smoothPossessionCamera(
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            PossessionClient.applyRotation();
        }
    }
}