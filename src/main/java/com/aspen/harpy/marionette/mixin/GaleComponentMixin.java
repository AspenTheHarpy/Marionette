package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.MaskAbilityClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
        targets = "moriyashiine.enchancement.common.component.entity.GaleComponent",
        remap = false
)
public abstract class GaleComponentMixin {

    @Shadow
    @Final
    private PlayerEntity obj;

    @Inject(
            method = "canUse()Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void marionette$prioritizeFolly(
            CallbackInfoReturnable<Boolean> cir
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (obj != client.player) {
            return;
        }

        if (MaskAbilityClient.shouldBlockGale()) {
            cir.setReturnValue(false);
        }
    }
}