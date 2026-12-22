package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.networking.PossessionNetworking;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Possession {

    private static final Map<UUID, PossessionState> POSSESSIONS =
            new HashMap<>();

    private record PossessionState(
            MobEntity target,
            Vec3d bodyPosition,
            boolean originalAI,
            boolean originalGravity,
            boolean originalSprinting,
            float originalHealth
    ) {}

    public static boolean isPossessing(ServerPlayerEntity player) {
        return POSSESSIONS.containsKey(player.getUuid());
    }

    public static MobEntity getTarget(ServerPlayerEntity player) {

        PossessionState state = POSSESSIONS.get(player.getUuid());

        return state == null ? null : state.target();
    }

    public static boolean isPossessed(MobEntity target) {

        return POSSESSIONS.values().stream()
                .anyMatch(state -> state.target() == target);
    }

    public static boolean start(
            ServerPlayerEntity player,
            MobEntity target
    ) {

        if (isPossessing(player)
                || isPossessed(target)
                || !player.isAlive()
                || !target.isAlive()
                || target.isRemoved()
                || player.getWorld() != target.getWorld()) {
            return false;
        }

        PossessionMovement.clear(player);

        PossessionState state = new PossessionState(
                target,
                player.getPos(),
                target.isAiDisabled(),
                target.hasNoGravity(),
                target.isSprinting(),
                player.getHealth()
        );

        POSSESSIONS.put(player.getUuid(), state);

        resetMovement(target);

        target.setTarget(null);
        target.setAiDisabled(true);
        target.setSprinting(false);

        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;

        PossessionNetworking.start(player, target);

        player.sendMessage(
                Text.literal(
                        "Possessing " + target.getName().getString()
                ),
                true
        );

        System.out.println(
                "[Marionette] Possession started: "
                        + player.getName().getString()
                        + " -> "
                        + target.getName().getString()
        );

        return true;
    }

    public static void tick(ServerPlayerEntity player) {

        PossessionState state = POSSESSIONS.get(player.getUuid());

        if (state == null) {
            return;
        }

        MobEntity target = state.target();

        if (!player.isAlive()
                || !target.isAlive()
                || target.isRemoved()
                || player.getWorld() != target.getWorld()) {

            release(player);
            return;
        }

        if (player.getHealth() < state.originalHealth()) {

            release(player);
            return;
        }

        if (!target.isAiDisabled()) {
            target.setAiDisabled(true);
        }

        target.setTarget(null);
        target.getNavigation().stop();

        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0;

        Vec3d position = state.bodyPosition();

        if (player.getPos().squaredDistanceTo(position) > 0.0001) {

            player.networkHandler.requestTeleport(
                    position.x,
                    position.y,
                    position.z,
                    player.getYaw(),
                    player.getPitch()
            );
        }
    }

    public static void release(ServerPlayerEntity player) {

        PossessionState state = POSSESSIONS.remove(player.getUuid());

        PossessionMovement.clear(player);

        if (state == null) {
            return;
        }

        MobEntity target = state.target();

        if (!target.isRemoved()) {

            resetMovement(target);

            target.setTarget(null);
            target.setNoGravity(state.originalGravity());
            target.setSprinting(state.originalSprinting());
            target.setAiDisabled(state.originalAI());

            target.velocityModified = true;

            System.out.println(
                    "[Marionette] Restored mob: "
                            + target.getName().getString()
                            + " | NoAI: "
                            + target.isAiDisabled()
                            + " | NoGravity: "
                            + target.hasNoGravity()
            );
        }

        if (player.networkHandler.isConnectionOpen()) {

            PossessionNetworking.end(player);

            player.sendMessage(
                    Text.literal("Possession released"),
                    true
            );
        }

        System.out.println(
                "[Marionette] Possession released: "
                        + player.getName().getString()
        );
    }

    private static void resetMovement(MobEntity target) {

        target.getNavigation().stop();

        target.setVelocity(Vec3d.ZERO);

        target.setMovementSpeed(0.0F);
        target.setForwardSpeed(0.0F);
        target.setSidewaysSpeed(0.0F);
        target.setUpwardSpeed(0.0F);

        target.setJumping(false);

        target.fallDistance = 0;
        target.velocityModified = true;
    }
}