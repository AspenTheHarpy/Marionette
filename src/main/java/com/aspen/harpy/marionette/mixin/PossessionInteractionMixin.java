package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import com.aspen.harpy.marionette.networking.PossessionCombatNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class PossessionInteractionMixin {

    @Inject(
            method = "doAttack",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$possessedAttack(
            CallbackInfoReturnable<Boolean> cir
    ) {

        if (!PossessionClient.isPossessing()) {
            return;
        }

        Entity target = PossessionClient.getTarget();

        if (target instanceof IronGolemEntity
                || target instanceof SnowGolemEntity) {

            System.out.println(
                    "[Marionette] Sending possession attack"
            );

            ClientPlayNetworking.send(
                    PossessionCombatNetworking.ATTACK_POSSESSION,
                    PacketByteBufs.empty()
            );
        }

        cir.setReturnValue(false);
    }

    @Inject(
            method = "doItemUse",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$preventItemUse(
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "handleBlockBreaking",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$preventBlockBreaking(
            boolean breaking,
            CallbackInfo ci
    ) {

        if (PossessionClient.isPossessing()) {
            ci.cancel();
        }
    }
}