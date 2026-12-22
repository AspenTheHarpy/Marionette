package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.ability.Possession;
import net.minecraft.entity.Entity;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerManager.class)
public abstract class PlayerManagerMixin {

    private Entity marionette$getListeningEntity(
            ServerPlayerEntity player
    ) {

        if (Possession.isPossessing(player)) {

            Entity target = Possession.getTarget(player);

            if (target != null
                    && target.isAlive()
                    && !target.isRemoved()
                    && target.getWorld() == player.getWorld()) {

                return target;
            }
        }

        return player;
    }

    @Redirect(
            method = "sendToAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;getX()D"
            )
    )
    private double marionette$getListeningX(
            ServerPlayerEntity player
    ) {

        return marionette$getListeningEntity(player).getX();
    }

    @Redirect(
            method = "sendToAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;getY()D"
            )
    )
    private double marionette$getListeningY(
            ServerPlayerEntity player
    ) {

        return marionette$getListeningEntity(player).getY();
    }

    @Redirect(
            method = "sendToAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;getZ()D"
            )
    )
    private double marionette$getListeningZ(
            ServerPlayerEntity player
    ) {

        return marionette$getListeningEntity(player).getZ();
    }
}