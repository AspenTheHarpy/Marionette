package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.PossessionClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.SoundListener;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {

    @Shadow
    @Final
    private SoundListener listener;

    @Inject(
            method = "updateListenerPosition",
            at = @At("TAIL")
    )
    private void marionette$updatePossessionListener(
            Camera camera,
            CallbackInfo ci
    ) {

        if (!PossessionClient.isPossessing()) {
            return;
        }

        Entity target = PossessionClient.getTarget();

        if (target == null || target.isRemoved()) {
            return;
        }

        Vec3d position = camera.getPos();

        listener.setPosition(position);

        listener.setOrientation(
                camera.getHorizontalPlane(),
                camera.getVerticalPlane()
        );
    }
}