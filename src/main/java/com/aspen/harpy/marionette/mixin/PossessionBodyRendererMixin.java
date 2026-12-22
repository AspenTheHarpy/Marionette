package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldRenderer.class)
public class PossessionBodyRendererMixin {

    @Redirect(
            method = "render",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/MinecraftClient;player:Lnet/minecraft/client/network/ClientPlayerEntity;",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD
            ),
            require = 0
    )
    private ClientPlayerEntity marionette$renderOriginalBody(
            MinecraftClient client
    ) {
        return client.player;
    }
}