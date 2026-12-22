package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.item.custom.CurtainCallItem;
import com.aspen.harpy.marionette.sound.ModSounds;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class GrandEntranceManager {

    public static final int DASH_COST = 100;
    public static final float DASH_DAMAGE = 12.0F;

    private static final double DASH_SPEED = 1.8;
    private static final int DASH_DURATION = 8;
    private static final double HITBOX_EXPANSION = 0.8;

    // Small forward correction while dashing.
    // This prevents ordinary movement friction from killing the launch.
    private static final double MIN_DASH_SPEED = 1.45;

    private static final Map<UUID, DashState> ACTIVE_DASHES =
            new HashMap<>();

    private GrandEntranceManager() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player :
                    server.getPlayerManager().getPlayerList()) {
                tick(player);
            }
        });
    }

    public static void start(ServerPlayerEntity player) {

        if (!player.isAlive()
                || player.isSpectator()
                || player.hasVehicle()
                || ACTIVE_DASHES.containsKey(player.getUuid())) {
            return;
        }

        ItemStack stack = player.getMainHandStack();

        if (!(stack.getItem() instanceof CurtainCallItem)) {
            return;
        }

        if (!CurtainCallItem.isBlocking(player)) {
            return;
        }

        if (!CurtainCallItem.consumeEnergy(stack, DASH_COST)) {
            return;
        }

        Vec3d direction = player.getRotationVec(1.0F).normalize();

        // Preserve existing momentum and add the dash launch.
        Vec3d launchVelocity = player.getVelocity().add(
                direction.multiply(DASH_SPEED)
        );

        player.setVelocity(launchVelocity);
        player.velocityModified = true;
        player.fallDistance = 0;

        ACTIVE_DASHES.put(
                player.getUuid(),
                new DashState(direction)
        );

        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                ModSounds.GRAND_ENTRANCE_DASH,
                SoundCategory.PLAYERS,
                1.0F,
                1.0F
        );
    }

    private static void tick(ServerPlayerEntity player) {

        DashState state = ACTIVE_DASHES.get(player.getUuid());

        if (state == null) {
            return;
        }

        if (!player.isAlive()
                || player.isSpectator()
                || player.isRemoved()) {
            ACTIVE_DASHES.remove(player.getUuid());
            return;
        }

        ServerWorld world = player.getServerWorld();

        Vec3d velocity = player.getVelocity();

        // Preserve vertical velocity so the dash can launch players
        // upwards or downwards when looking in those directions.
        Vec3d horizontalDirection = new Vec3d(
                state.direction.x,
                0,
                state.direction.z
        );

        if (horizontalDirection.lengthSquared() > 0.0001) {
            horizontalDirection = horizontalDirection.normalize();

            Vec3d horizontalVelocity = new Vec3d(
                    velocity.x,
                    0,
                    velocity.z
            );

            double forwardSpeed =
                    horizontalVelocity.dotProduct(horizontalDirection);

            // Only correct velocity if the player has lost too much
            // forward momentum. Never overwrite stronger momentum.
            if (forwardSpeed < MIN_DASH_SPEED) {
                Vec3d correction = horizontalDirection.multiply(
                        MIN_DASH_SPEED - forwardSpeed
                );

                velocity = velocity.add(correction);
            }
        }

        player.setVelocity(velocity);
        player.velocityModified = true;
        player.fallDistance = 0;

        // Damage entities around the player.
        Box hitbox = player.getBoundingBox()
                .expand(HITBOX_EXPANSION);

        for (LivingEntity target : world.getEntitiesByClass(
                LivingEntity.class,
                hitbox,
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isSpectator()
                        && !entity.isTeammate(player)
        )) {

            if (!state.hitTargets.add(target.getUuid())) {
                continue;
            }

            boolean damaged = target.damage(
                    player.getDamageSources().playerAttack(player),
                    DASH_DAMAGE
            );

            if (damaged) {
                world.playSound(
                        null,
                        target.getBlockPos(),
                        ModSounds.GRAND_ENTRANCE_HIT,
                        SoundCategory.PLAYERS,
                        1.0F,
                        1.0F
                );
            }
        }

        state.remainingTicks--;

        if (state.remainingTicks <= 0) {

            // Remove dash tracking WITHOUT touching the player's velocity.
            ACTIVE_DASHES.remove(player.getUuid());
        }
    }

    public static void cancel(ServerPlayerEntity player) {
        // Cancelling the ability must not kill existing momentum.
        ACTIVE_DASHES.remove(player.getUuid());
    }

    private static class DashState {

        private final Vec3d direction;

        private final Set<UUID> hitTargets = new HashSet<>();

        private int remainingTicks = DASH_DURATION;

        private DashState(Vec3d direction) {
            this.direction = direction;
        }
    }
}
