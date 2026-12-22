
package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PossessionMovement {

    private static final double GRAVITY = 0.08;
    private static final double JUMP_STRENGTH = 0.42;
    private static final double SPRINT_MULTIPLIER = 1.5;

    private static final double SWIM_SPEED = 0.20;
    private static final double AXOLOTL_SWIM_SPEED = 0.08;

    private static final Map<UUID, MovementState> STATES =
            new HashMap<>();

    private static class MovementState {

        double verticalVelocity = 0;
        Vec3d horizontalVelocity = Vec3d.ZERO;

        boolean flying = false;
        boolean grounded = false;
        boolean jumpHeld = false;

        long lastMovementTick = Long.MIN_VALUE;
    }

    public static boolean canFly(MobEntity target) {
        return target instanceof BatEntity
                || target instanceof ParrotEntity
                || target instanceof BeeEntity;
    }

    public static boolean canSwim(MobEntity target) {
        return target instanceof FishEntity
                || target instanceof SquidEntity
                || target instanceof DolphinEntity
                || target instanceof AxolotlEntity;
    }

    public static boolean canSprint(MobEntity target) {
        return !(target instanceof IronGolemEntity)
                && !(target instanceof SnowGolemEntity)
                && !(target instanceof BatEntity)
                && !(target instanceof BeeEntity)
                && !(target instanceof ParrotEntity)
                && !(target instanceof FrogEntity);
    }

    public static void move(
            ServerPlayerEntity player,
            float forward,
            float sideways,
            boolean jumping,
            boolean secondary
    ) {

        if (!Possession.isPossessing(player)) {
            clear(player);
            return;
        }

        MobEntity target = Possession.getTarget(player);

        if (target == null
                || !target.isAlive()
                || target.isRemoved()
                || target.getWorld() != player.getWorld()) {
            return;
        }

        if (!Float.isFinite(forward)
                || !Float.isFinite(sideways)) {
            return;
        }

        MovementState state = STATES.computeIfAbsent(
                player.getUuid(),
                uuid -> {
                    MovementState created = new MovementState();

                    created.grounded = isGrounded(target);
                    created.flying =
                            canFly(target) && !created.grounded;

                    return created;
                }
        );

        long currentTick = target.getWorld().getTime();

        if (state.lastMovementTick == currentTick) {
            return;
        }

        state.lastMovementTick = currentTick;

        forward = MathHelper.clamp(forward, -1.0F, 1.0F);
        sideways = MathHelper.clamp(sideways, -1.0F, 1.0F);

        boolean jumpPressed = jumping && !state.jumpHeld;

        state.jumpHeld = jumping;

        double speedMultiplier =
                PorcelainMaskAbilities.getPossessionSpeedMultiplier(
                        player
                );

        target.setNoGravity(true);

        if (canSwim(target) && target.isTouchingWater()) {

            state.flying = false;
            state.verticalVelocity = 0;

            swim(
                    target,
                    forward,
                    sideways,
                    jumping,
                    secondary,
                    speedMultiplier
            );

        } else if (canFly(target)) {

            if (jumpPressed && !state.flying) {
                state.flying = true;
                state.verticalVelocity = 0;
            }

            if (state.flying) {

                fly(
                        target,
                        state,
                        forward,
                        sideways,
                        jumping,
                        secondary,
                        speedMultiplier
                );

            } else {

                walk(
                        target,
                        state,
                        forward,
                        sideways,
                        false,
                        false,
                        speedMultiplier
                );
            }

        } else if (target instanceof FrogEntity) {

            state.flying = false;

            moveFrog(
                    target,
                    state,
                    forward,
                    sideways,
                    jumpPressed,
                    speedMultiplier
            );

        } else {

            state.flying = false;

            walk(
                    target,
                    state,
                    forward,
                    sideways,
                    jumpPressed,
                    secondary,
                    speedMultiplier
            );
        }

        target.setVelocity(Vec3d.ZERO);
        target.velocityModified = true;
    }

    private static boolean isGrounded(MobEntity target) {

        return !target.getWorld().isSpaceEmpty(
                target,
                target.getBoundingBox().offset(0, -0.05, 0)
        );
    }

    private static void walk(
            MobEntity target,
            MovementState state,
            float forward,
            float sideways,
            boolean jumping,
            boolean sprinting,
            double speedMultiplier
    ) {

        state.grounded = isGrounded(target);

        Vec3d input = new Vec3d(sideways, 0, forward);

        if (input.lengthSquared() > 1.0) {
            input = input.normalize();
        }

        double speed = target.getAttributeValue(
                EntityAttributes.GENERIC_MOVEMENT_SPEED
        ) * speedMultiplier;

        boolean shouldSprint =
                sprinting
                        && canSprint(target)
                        && forward > 0;

        if (shouldSprint) {
            speed *= SPRINT_MULTIPLIER;
        }

        target.setSprinting(shouldSprint);

        Vec3d horizontal = input.rotateY(
                -target.getYaw() * MathHelper.RADIANS_PER_DEGREE
        ).multiply(speed);

        if (state.grounded && state.verticalVelocity <= 0) {

            state.verticalVelocity = -0.08;

            if (jumping) {
                state.verticalVelocity = getJumpStrength(target);
            }

        } else {

            state.verticalVelocity -= GRAVITY;
            state.verticalVelocity *= 0.98;
        }

        if (target instanceof ChickenEntity
                && state.verticalVelocity < -0.15) {
            state.verticalVelocity = -0.15;
        }

        state.verticalVelocity = Math.max(
                state.verticalVelocity,
                -3.92
        );

        double previousY = target.getY();
        double requestedY = state.verticalVelocity;

        target.move(
                MovementType.SELF,
                new Vec3d(
                        horizontal.x,
                        requestedY,
                        horizontal.z
                )
        );

        double actualY = target.getY() - previousY;

        if (Math.abs(actualY - requestedY) > 0.0001) {

            if (requestedY < 0) {
                state.grounded = true;
            }

            state.verticalVelocity = 0;
        }
    }

    private static void moveFrog(
            MobEntity target,
            MovementState state,
            float forward,
            float sideways,
            boolean jumping,
            double speedMultiplier
    ) {

        state.grounded = isGrounded(target);

        target.setSprinting(false);

        Vec3d input = new Vec3d(sideways, 0, forward);

        if (input.lengthSquared() > 1.0) {
            input = input.normalize();
        }

        Vec3d direction = input.rotateY(
                -target.getYaw() * MathHelper.RADIANS_PER_DEGREE
        );

        if (state.grounded && state.verticalVelocity <= 0) {

            state.verticalVelocity = -0.08;

            state.horizontalVelocity =
                    direction.multiply(0.08 * speedMultiplier);

            if (jumping) {

                state.verticalVelocity = 0.85;

                Vec3d jumpDirection = direction;

                if (jumpDirection.lengthSquared() < 0.0001) {

                    jumpDirection = new Vec3d(0, 0, 1)
                            .rotateY(
                                    -target.getYaw()
                                            * MathHelper.RADIANS_PER_DEGREE
                            );
                }

                state.horizontalVelocity =
                        jumpDirection.multiply(
                                0.30 * speedMultiplier
                        );
            }

        } else {

            state.verticalVelocity -= GRAVITY;
            state.verticalVelocity *= 0.98;

            if (direction.lengthSquared() > 0.0001) {

                Vec3d desiredVelocity = direction.multiply(
                        0.30 * speedMultiplier
                );

                state.horizontalVelocity =
                        state.horizontalVelocity.lerp(
                                desiredVelocity,
                                0.04
                        );
            }
        }

        state.verticalVelocity = Math.max(
                state.verticalVelocity,
                -3.92
        );

        double previousX = target.getX();
        double previousY = target.getY();
        double previousZ = target.getZ();

        double requestedX = state.horizontalVelocity.x;
        double requestedY = state.verticalVelocity;
        double requestedZ = state.horizontalVelocity.z;

        target.move(
                MovementType.SELF,
                new Vec3d(
                        requestedX,
                        requestedY,
                        requestedZ
                )
        );

        double actualX = target.getX() - previousX;
        double actualY = target.getY() - previousY;
        double actualZ = target.getZ() - previousZ;

        if (Math.abs(actualY - requestedY) > 0.0001) {

            if (requestedY < 0) {

                state.grounded = true;
                state.horizontalVelocity = Vec3d.ZERO;
            }

            state.verticalVelocity = 0;
        }

        if (Math.abs(actualX - requestedX) > 0.0001) {

            state.horizontalVelocity = new Vec3d(
                    0,
                    0,
                    state.horizontalVelocity.z
            );
        }

        if (Math.abs(actualZ - requestedZ) > 0.0001) {

            state.horizontalVelocity = new Vec3d(
                    state.horizontalVelocity.x,
                    0,
                    0
            );
        }
    }

    private static double getJumpStrength(MobEntity target) {

        if (target instanceof RabbitEntity) {
            return 0.50;
        }

        if (target instanceof HorseEntity) {
            return 0.65;
        }

        if (target instanceof IronGolemEntity) {
            return 0.30;
        }

        return JUMP_STRENGTH;
    }

    private static void fly(
            MobEntity target,
            MovementState state,
            float forward,
            float sideways,
            boolean ascending,
            boolean descending,
            double speedMultiplier
    ) {

        target.setSprinting(false);
        target.fallDistance = 0;

        Vec3d direction = directionalMovement(
                target,
                forward,
                sideways,
                ascending,
                descending
        );

        Vec3d movement = direction.multiply(
                getFlightSpeed(target) * speedMultiplier
        );

        target.move(
                MovementType.SELF,
                movement
        );

        if (!ascending
                && movement.y <= 0
                && isGrounded(target)) {

            state.flying = false;
            state.grounded = true;
            state.verticalVelocity = 0;
        }
    }

    private static double getFlightSpeed(MobEntity target) {

        if (target instanceof BeeEntity) {
            return 0.30;
        }

        if (target instanceof BatEntity) {
            return 0.22;
        }

        return 0.25;
    }

    private static void swim(
            MobEntity target,
            float forward,
            float sideways,
            boolean ascending,
            boolean boosting,
            double speedMultiplier
    ) {

        double speed;

        if (target instanceof AxolotlEntity) {
            speed = AXOLOTL_SWIM_SPEED;
        } else if (target instanceof DolphinEntity) {
            speed = 0.35;
        } else {
            speed = SWIM_SPEED;
        }

        if (boosting) {
            speed *= SPRINT_MULTIPLIER;
        }

        speed *= speedMultiplier;

        target.setSprinting(false);
        target.fallDistance = 0;

        Vec3d movement = directionalMovement(
                target,
                forward,
                sideways,
                ascending,
                false
        ).multiply(speed);

        target.move(
                MovementType.SELF,
                movement
        );
    }

    private static Vec3d directionalMovement(
            MobEntity target,
            float forward,
            float sideways,
            boolean ascending,
            boolean descending
    ) {

        Vec3d forwardDirection = target.getRotationVector();

        Vec3d sidewaysDirection = new Vec3d(
                1, 0, 0
        ).rotateY(
                -target.getYaw() * MathHelper.RADIANS_PER_DEGREE
        );

        Vec3d movement = forwardDirection.multiply(forward)
                .add(sidewaysDirection.multiply(sideways));

        if (ascending) {
            movement = movement.add(0, 1, 0);
        }

        if (descending) {
            movement = movement.add(0, -1, 0);
        }

        if (movement.lengthSquared() > 1.0) {
            movement = movement.normalize();
        }

        return movement;
    }

    public static void clear(ServerPlayerEntity player) {
        STATES.remove(player.getUuid());
    }
}