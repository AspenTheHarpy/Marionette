
package com.aspen.harpy.marionette.item.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ParasolItem extends Item {

    // Normal gliding descent speed.
    private static final double GLIDE_SPEED = -0.08D;

    // Maximum additional descent speed when looking down.
    private static final double MAX_LOOK_DOWN_SPEED = 0.22D;

    // Maximum fall speed while using the Parasol.
    private static final double MAX_FALL_SPEED = -0.30D;

    public ParasolItem(Settings settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            World world,
            Entity entity,
            int slot,
            boolean selected
    ) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (!(entity instanceof PlayerEntity player)) {
            return;
        }

        // Only activate while the Parasol is held.
        if (player.getMainHandStack() != stack
                && player.getOffHandStack() != stack) {
            return;
        }

        // Don't interfere with creative flight or spectator mode.
        if (player.getAbilities().flying || player.isSpectator()) {
            return;
        }

        // Don't interfere with grounded, swimming, or climbing movement.
        if (player.isOnGround()
                || player.isTouchingWater()
                || player.isClimbing()) {
            return;
        }

        Vec3d velocity = player.getVelocity();

        // Only glide while falling.
        // Jumping and upward movement remain completely untouched.
        if (velocity.y >= 0.0D) {
            return;
        }

        float pitch = player.getPitch();

        double verticalSpeed = GLIDE_SPEED;

        // Looking down makes the player descend faster.
        if (pitch > 15.0F) {
            double lookDown = MathHelper.clamp(
                    (pitch - 15.0F) / 75.0F,
                    0.0F,
                    1.0F
            );

            verticalSpeed -= lookDown * MAX_LOOK_DOWN_SPEED;
        }

        // Looking up slows the descent, but never creates upward lift.
        if (pitch < -15.0F) {
            double lookUp = MathHelper.clamp(
                    (-pitch - 15.0F) / 75.0F,
                    0.0F,
                    1.0F
            );

            verticalSpeed += lookUp * 0.08D;
        }

        // Never allow the Parasol to force upward movement.
        verticalSpeed = Math.min(verticalSpeed, 0.0D);

        // Limit maximum downward speed.
        verticalSpeed = Math.max(verticalSpeed, MAX_FALL_SPEED);

        // Preserve horizontal velocity so the player can move normally.
        player.setVelocity(
                velocity.x,
                verticalSpeed,
                velocity.z
        );

        player.velocityModified = true;
    }
}
