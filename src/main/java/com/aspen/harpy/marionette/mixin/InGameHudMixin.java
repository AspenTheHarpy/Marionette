package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(
            method = "renderHotbar",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideHotbar(
            float tickDelta,
            DrawContext context,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderStatusBars",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideStatusBars(
            DrawContext context,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderExperienceBar",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideExperienceBar(
            DrawContext context,
            int x,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderMountHealth",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideMountHealth(
            DrawContext context,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "renderHeldItemTooltip",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$hideHeldItemTooltip(
            DrawContext context,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }
}