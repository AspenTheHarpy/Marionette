package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.entity.ThreadVisuals;
import com.aspen.harpy.marionette.sound.ModSounds;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class ThreadTheNeedle {

    private static final Map<UUID, LivingEntity> ACTIVE_LUNGES = new HashMap<>();
    private static final Map<UUID, Integer> LUNGE_TIMERS = new HashMap<>();

    private static final Map<UUID, Vec3d> FROZEN_POSITIONS = new HashMap<>();
    private static final Map<UUID, LivingEntity> FROZEN_TARGETS = new HashMap<>();
    private static final Map<UUID, Boolean> ORIGINAL_AI = new HashMap<>();
    private static final Map<UUID, Boolean> ORIGINAL_GRAVITY = new HashMap<>();
    private static final Map<UUID, UUID> FROZEN_OWNERS = new HashMap<>();

    private static final Map<UUID, Set<UUID>> PIERCED_TARGETS = new HashMap<>();

    private static final Map<UUID, LivingEntity> PENDING_BOUNCES = new HashMap<>();
    private static final Map<UUID, Integer> BOUNCE_TIMERS = new HashMap<>();

    private static final Map<UUID, Integer> SNAP_TIMERS = new HashMap<>();
    private static final Map<UUID, Long> TENSION_START_TIMES = new HashMap<>();

    private static final double LUNGE_SPEED = 2.0;
    private static final double STOP_DISTANCE = 1.5;
    private static final int MAX_LUNGE_TICKS = 20;

    private static final double BOUNCE_RANGE = 10.0;
    private static final int MAX_TARGETS = 5;
    private static final int BOUNCE_DELAY = 4;

    public static final int SNAP_DELAY = 50;
    public static final int BREAK_DURATION = 20;

    private static final float SNAP_DAMAGE = 6.0f;

    public static void startLunge(PlayerEntity player, LivingEntity target) {

        if (FROZEN_TARGETS.containsKey(target.getUuid())) {
            return;
        }

        PIERCED_TARGETS.putIfAbsent(
                player.getUuid(),
                new LinkedHashSet<>()
        );

        ACTIVE_LUNGES.put(player.getUuid(), target);
        LUNGE_TIMERS.put(player.getUuid(), MAX_LUNGE_TICKS);

        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                ModSounds.NEEDLEPOINT_LUNGE,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f
        );
    }

    public static void tick(PlayerEntity player) {

        UUID uuid = player.getUuid();

        if (!player.isAlive()) {
            if (isActive(player)) {
                cancelAbility(player);
            }

            return;
        }

        // Snap countdown.
        Integer snapDelay = SNAP_TIMERS.get(uuid);

        if (snapDelay != null) {

            if (snapDelay > 1) {
                SNAP_TIMERS.put(uuid, snapDelay - 1);
            } else {
                snapThreads(player);
            }

            return;
        }

        // Bounce countdown.
        if (PENDING_BOUNCES.containsKey(uuid)) {

            int delay = BOUNCE_TIMERS.getOrDefault(uuid, 0);

            if (delay > 1) {
                BOUNCE_TIMERS.put(uuid, delay - 1);
                return;
            }

            LivingEntity nextTarget = PENDING_BOUNCES.remove(uuid);
            BOUNCE_TIMERS.remove(uuid);

            if (nextTarget.isAlive()
                    && !nextTarget.isRemoved()
                    && nextTarget.getWorld() == player.getWorld()
                    && !FROZEN_TARGETS.containsKey(nextTarget.getUuid())) {

                startLunge(player, nextTarget);

            } else {
                startTension(player);
            }

            return;
        }

        LivingEntity target = ACTIVE_LUNGES.get(uuid);

        if (target == null) {
            return;
        }

        int remaining = LUNGE_TIMERS.getOrDefault(uuid, 0);

        if (remaining <= 0
                || !target.isAlive()
                || target.isRemoved()
                || target.getWorld() != player.getWorld()
                || FROZEN_TARGETS.containsKey(target.getUuid())) {

            cancelAbility(player);
            return;
        }

        LUNGE_TIMERS.put(uuid, remaining - 1);

        Vec3d offset = target.getPos().subtract(player.getPos());
        double distance = offset.length();

        // Small tolerance prevents the lunge getting stuck
        // just outside the stopping distance.
        if (distance <= STOP_DISTANCE + 0.05) {

            stopLunge(player);

            Set<UUID> pierced = PIERCED_TARGETS.get(uuid);
            pierced.add(target.getUuid());

            int hitCount = pierced.size();
            float pitch = 0.75f + hitCount * 0.1f;

            target.damage(
                    player.getWorld().getDamageSources().playerAttack(player),
                    4.0f
            );

            if (target.isAlive()) {
                freezeTarget(player, target);
                ThreadVisuals.hit(player, target);
            }

            player.getWorld().playSound(
                    null,
                    target.getBlockPos(),
                    ModSounds.NEEDLEPOINT_PIERCE,
                    SoundCategory.PLAYERS,
                    1.0f,
                    pitch
            );

            if (hitCount < MAX_TARGETS) {

                LivingEntity nextTarget = findNextTarget(player, target);

                if (nextTarget != null) {
                    scheduleBounce(player, nextTarget);
                    return;
                }
            }

            startTension(player);
            return;
        }

        double speed = Math.min(
                LUNGE_SPEED,
                distance - STOP_DISTANCE
        );

        player.setVelocity(offset.normalize().multiply(speed));
        player.velocityModified = true;
    }

    private static void stopLunge(PlayerEntity player) {

        ACTIVE_LUNGES.remove(player.getUuid());
        LUNGE_TIMERS.remove(player.getUuid());

        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
    }

    private static void freezeTarget(
            PlayerEntity player,
            LivingEntity target
    ) {

        UUID uuid = target.getUuid();

        FROZEN_TARGETS.put(uuid, target);
        FROZEN_POSITIONS.put(uuid, target.getPos());
        FROZEN_OWNERS.put(uuid, player.getUuid());

        // Preserve the original gravity setting.
        ORIGINAL_GRAVITY.put(uuid, target.hasNoGravity());
        target.setNoGravity(true);

        target.setVelocity(Vec3d.ZERO);
        target.velocityModified = true;
        target.fallDistance = 0.0f;

        // Preserve the original AI setting.
        if (target instanceof MobEntity mob) {
            ORIGINAL_AI.put(uuid, mob.isAiDisabled());
            mob.setAiDisabled(true);
        }
    }

    public static void tickFrozenTargets() {

        if (FROZEN_TARGETS.isEmpty()) {
            return;
        }

        for (UUID uuid : new ArrayList<>(FROZEN_TARGETS.keySet())) {

            LivingEntity target = FROZEN_TARGETS.get(uuid);
            Vec3d position = FROZEN_POSITIONS.get(uuid);
            UUID owner = FROZEN_OWNERS.get(uuid);

            Set<UUID> pierced = PIERCED_TARGETS.get(owner);

            if (target == null
                    || !target.isAlive()
                    || target.isRemoved()
                    || position == null
                    || pierced == null
                    || !pierced.contains(uuid)) {

                releaseTarget(uuid);
                continue;
            }

            // Only synchronize velocity when necessary.
            if (target.getVelocity().lengthSquared() > 0.000001) {

                target.setVelocity(Vec3d.ZERO);
                target.velocityModified = true;
            }

            target.fallDistance = 0.0f;

            // Only reposition entities that have actually moved.
            if (target.getPos().squaredDistanceTo(position) > 0.000001) {

                target.refreshPositionAndAngles(
                        position.x,
                        position.y,
                        position.z,
                        target.getYaw(),
                        target.getPitch()
                );
            }
        }
    }

    private static LivingEntity findNextTarget(
            PlayerEntity player,
            LivingEntity previousTarget
    ) {

        Set<UUID> pierced = PIERCED_TARGETS.get(player.getUuid());

        double rangeSquared = BOUNCE_RANGE * BOUNCE_RANGE;

        List<LivingEntity> candidates =
                previousTarget.getWorld().getEntitiesByClass(
                        LivingEntity.class,
                        previousTarget.getBoundingBox().expand(BOUNCE_RANGE),
                        entity -> entity != player
                                && entity.isAlive()
                                && !entity.isSpectator()
                                && !pierced.contains(entity.getUuid())
                                && !FROZEN_TARGETS.containsKey(entity.getUuid())
                                && entity.squaredDistanceTo(previousTarget)
                                <= rangeSquared
                );

        LivingEntity closest = null;
        double closestDistance = rangeSquared;

        for (LivingEntity candidate : candidates) {

            double distance =
                    candidate.squaredDistanceTo(previousTarget);

            // Avoid unnecessary line-of-sight checks.
            if (distance <= closestDistance
                    && previousTarget.canSee(candidate)) {

                closest = candidate;
                closestDistance = distance;
            }
        }

        return closest;
    }

    private static void scheduleBounce(
            PlayerEntity player,
            LivingEntity target
    ) {

        PENDING_BOUNCES.put(player.getUuid(), target);
        BOUNCE_TIMERS.put(player.getUuid(), BOUNCE_DELAY);
    }

    private static void startTension(PlayerEntity player) {

        UUID uuid = player.getUuid();

        SNAP_TIMERS.put(uuid, SNAP_DELAY);

        // Record real-world time for debugging.
        TENSION_START_TIMES.put(uuid, System.nanoTime());

        ThreadVisuals.tension(player);

        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                ModSounds.NEEDLEPOINT_TENSION,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f
        );

        System.out.println(
                "[Marionette] Tension started. Expected duration: "
                        + SNAP_DELAY / 20.0
                        + " seconds."
        );
    }

    private static void releaseTarget(UUID uuid) {

        LivingEntity target = FROZEN_TARGETS.remove(uuid);

        FROZEN_POSITIONS.remove(uuid);
        FROZEN_OWNERS.remove(uuid);

        Boolean originalGravity = ORIGINAL_GRAVITY.remove(uuid);
        Boolean originalAi = ORIGINAL_AI.remove(uuid);

        if (target == null) {
            return;
        }

        if (originalGravity != null) {
            target.setNoGravity(originalGravity);
        }

        if (target instanceof MobEntity mob && originalAi != null) {
            mob.setAiDisabled(originalAi);
        }
    }

    private static void snapThreads(PlayerEntity player) {

        UUID uuid = player.getUuid();

        Long startTime = TENSION_START_TIMES.remove(uuid);

        if (startTime != null) {

            double elapsed =
                    (System.nanoTime() - startTime)
                            / 1_000_000_000.0;

            double estimatedTps = SNAP_DELAY / elapsed;

            System.out.printf(
                    "[Marionette] Snap after %.3f seconds. "
                            + "Expected %.3f seconds. "
                            + "Estimated TPS: %.2f%n",
                    elapsed,
                    SNAP_DELAY / 20.0,
                    estimatedTps
            );
        }

        ThreadVisuals.snap(player);

        Set<UUID> pierced = PIERCED_TARGETS.remove(uuid);
        SNAP_TIMERS.remove(uuid);

        if (pierced == null) {
            return;
        }

        for (UUID targetUuid : pierced) {

            if (!uuid.equals(FROZEN_OWNERS.get(targetUuid))) {
                continue;
            }

            LivingEntity target = FROZEN_TARGETS.get(targetUuid);

            releaseTarget(targetUuid);

            if (target != null
                    && target.isAlive()
                    && target.getWorld() == player.getWorld()) {

                target.damage(
                        player.getWorld()
                                .getDamageSources()
                                .playerAttack(player),
                        SNAP_DAMAGE
                );
            }
        }

        player.getWorld().playSound(
                null,
                player.getBlockPos(),
                ModSounds.NEEDLEPOINT_SNAP,
                SoundCategory.PLAYERS,
                1.0f,
                0.9f
        );
    }

    public static boolean isActive(PlayerEntity player) {

        UUID uuid = player.getUuid();

        return ACTIVE_LUNGES.containsKey(uuid)
                || PENDING_BOUNCES.containsKey(uuid)
                || SNAP_TIMERS.containsKey(uuid);
    }

    public static void cancelAbility(PlayerEntity player) {

        ThreadVisuals.cancel(player);

        UUID uuid = player.getUuid();

        stopLunge(player);

        PENDING_BOUNCES.remove(uuid);
        BOUNCE_TIMERS.remove(uuid);
        SNAP_TIMERS.remove(uuid);
        TENSION_START_TIMES.remove(uuid);

        Set<UUID> pierced = PIERCED_TARGETS.remove(uuid);

        if (pierced != null) {

            for (UUID targetUuid : pierced) {

                if (uuid.equals(FROZEN_OWNERS.get(targetUuid))) {
                    releaseTarget(targetUuid);
                }
            }
        }
    }
}