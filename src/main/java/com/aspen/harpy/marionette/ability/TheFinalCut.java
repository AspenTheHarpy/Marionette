package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.entity.ThreadVisuals;
import com.aspen.harpy.marionette.networking.AnimationNetworking;
import com.aspen.harpy.marionette.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TheFinalCut {

    public static final int COOLDOWN = 20 * 20;

    private static final int WINDUP_DURATION = 30;
    private static final int SPIN_DURATION = 26;
    private static final int TENSION_DURATION = 50;

    private static final int WINDUP = WINDUP_DURATION;
    private static final int SPIN_END = WINDUP + SPIN_DURATION;
    private static final int SNAP_TICK = SPIN_END + TENSION_DURATION;

    private static final int THREAD_COUNT = 10;

    private static final double RADIUS = 5.0;

    private static final float SWEEP_DAMAGE = 8.0F;
    private static final float SNAP_DAMAGE = 6.0F;

    private static final DustParticleEffect CRIMSON =
            new DustParticleEffect(
                    new Vector3f(0.85F, 0.025F, 0.08F),
                    1.2F
            );

    private static final DustParticleEffect BRIGHT_CRIMSON =
            new DustParticleEffect(
                    new Vector3f(1.0F, 0.25F, 0.32F),
                    0.8F
            );

    private static final Map<UUID, AttackState> ACTIVE =
            new HashMap<>();

    private static final Map<UUID, FrozenTarget> FROZEN =
            new HashMap<>();

    private static class AttackState {

        private int ticks;
        private int spawnedThreads;

        private float startingYaw;

        private final RegistryKey<World> dimension;

        private Vec3d threadOrigin;

        private final Set<UUID> hitTargets =
                new HashSet<>();

        private final Set<UUID> frozenTargets =
                new HashSet<>();

        private AttackState(ServerPlayerEntity player) {

            this.startingYaw = player.getYaw();

            this.dimension =
                    player.getWorld().getRegistryKey();

            this.threadOrigin = player.getPos();
        }
    }

    private static class FrozenTarget {

        private final LivingEntity entity;
        private final Vec3d position;
        private final World world;

        private final boolean originalGravity;
        private final boolean originalAI;

        private final Set<UUID> owners =
                new HashSet<>();

        private FrozenTarget(LivingEntity entity) {

            this.entity = entity;
            this.position = entity.getPos();
            this.world = entity.getWorld();

            this.originalGravity = entity.hasNoGravity();

            this.originalAI =
                    entity instanceof MobEntity mob
                            && mob.isAiDisabled();
        }
    }

    public static boolean isActive(ServerPlayerEntity player) {

        return ACTIVE.containsKey(player.getUuid());
    }

    public static boolean isFrozen(LivingEntity entity) {

        return FROZEN.containsKey(entity.getUuid());
    }

    public static boolean start(ServerPlayerEntity player) {

        if (!player.isAlive()
                || player.isSpectator()
                || isActive(player)
                || isFrozen(player)
                || Possession.isPossessing(player)) {

            return false;
        }

        ThreadVisuals.cancelFixed(player);

        AttackState state = new AttackState(player);

        ACTIVE.put(player.getUuid(), state);

        playSound(
                player,
                ModSounds.THREADWEAVER_WINDUP,
                1.0F,
                1.0F
        );

        return true;
    }

    public static void tick(ServerPlayerEntity player) {

        AttackState state = ACTIVE.get(player.getUuid());

        if (state == null) {
            return;
        }

        if (!player.isAlive()
                || player.isSpectator()
                || isFrozen(player)
                || Possession.isPossessing(player)
                || !player.getWorld().getRegistryKey()
                .equals(state.dimension)) {

            cancel(player);
            return;
        }

        state.ticks++;

        tickFrozenTargets(player, state);

        if (state.ticks < WINDUP) {
            return;
        }

        if (state.ticks == WINDUP) {

            state.threadOrigin = player.getPos();
            state.startingYaw = player.getYaw();

            AnimationNetworking.playFinalCut(player);

            playSound(
                    player,
                    ModSounds.THREADWEAVER_SPIN,
                    1.2F,
                    1.0F
            );
        }

        if (state.ticks < SPIN_END) {

            sweep(player, state);
            renderSweep(player, state);
            spawnThreads(player, state);

            return;
        }

        if (state.ticks == SPIN_END) {

            ThreadVisuals.tensionFixed(
                    player,
                    TENSION_DURATION
            );

            playSoundAt(
                    player.getServerWorld(),
                    state.threadOrigin,
                    ModSounds.NEEDLEPOINT_TENSION,
                    1.0F,
                    1.0F
            );

            return;
        }

        if (state.ticks >= SNAP_TICK) {

            try {

                snap(player, state);

            } finally {

                releaseAll(player, state);

                ACTIVE.remove(player.getUuid());
            }
        }
    }

    private static void sweep(
            ServerPlayerEntity player,
            AttackState state
    ) {

        ServerWorld world = player.getServerWorld();

        boolean hitSomething = false;

        for (LivingEntity target :
                world.getEntitiesByClass(
                        LivingEntity.class,
                        player.getBoundingBox().expand(
                                RADIUS,
                                1.5,
                                RADIUS
                        ),
                        entity -> entity != player
                                && entity.isAlive()
                                && !entity.isSpectator()
                                && !player.isTeammate(entity)
                )) {

            if (state.hitTargets.contains(target.getUuid())) {
                continue;
            }

            if (player.squaredDistanceTo(target)
                    > RADIUS * RADIUS) {

                continue;
            }

            if (!player.canSee(target)) {
                continue;
            }

            boolean damaged = target.damage(
                    player.getDamageSources().playerAttack(player),
                    SWEEP_DAMAGE
            );

            if (!damaged) {
                continue;
            }

            state.hitTargets.add(target.getUuid());

            if (target.isAlive()) {

                freezeTarget(player, state, target);
            }

            world.spawnParticles(
                    BRIGHT_CRIMSON,
                    target.getX(),
                    target.getBodyY(0.5),
                    target.getZ(),
                    12,
                    0.25,
                    0.35,
                    0.25,
                    0.0
            );

            hitSomething = true;
        }

        if (hitSomething) {

            playSound(
                    player,
                    ModSounds.THREADWEAVER_IMPACT,
                    0.9F,
                    0.9F + world.getRandom().nextFloat() * 0.2F
            );
        }
    }

    private static void freezeTarget(
            ServerPlayerEntity player,
            AttackState state,
            LivingEntity target
    ) {

        UUID uuid = target.getUuid();

        FrozenTarget frozen = FROZEN.computeIfAbsent(
                uuid,
                ignored -> new FrozenTarget(target)
        );

        frozen.owners.add(player.getUuid());

        state.frozenTargets.add(uuid);

        target.stopRiding();

        applyFreeze(frozen);
    }

    private static void applyFreeze(FrozenTarget frozen) {

        LivingEntity target = frozen.entity;

        target.setNoGravity(true);

        target.setVelocity(Vec3d.ZERO);
        target.velocityModified = true;

        target.fallDistance = 0.0F;

        target.setSprinting(false);

        if (target instanceof MobEntity mob) {

            mob.setAiDisabled(true);
            mob.getNavigation().stop();
            mob.setJumping(false);
        }

        Vec3d position = frozen.position;

        if (target.getPos().squaredDistanceTo(position)
                > 0.000001) {

            if (target instanceof ServerPlayerEntity player) {

                player.networkHandler.requestTeleport(
                        position.x,
                        position.y,
                        position.z,
                        player.getYaw(),
                        player.getPitch()
                );

            } else {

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

    private static void tickFrozenTargets(
            ServerPlayerEntity player,
            AttackState state
    ) {

        var iterator = state.frozenTargets.iterator();

        while (iterator.hasNext()) {

            UUID uuid = iterator.next();

            FrozenTarget frozen = FROZEN.get(uuid);

            if (frozen == null) {

                iterator.remove();
                continue;
            }

            LivingEntity target = frozen.entity;

            if (!target.isAlive()
                    || target.isRemoved()
                    || target.isSpectator()
                    || target.getWorld() != frozen.world) {

                releaseTarget(player.getUuid(), uuid);

                iterator.remove();

                continue;
            }

            applyFreeze(frozen);
        }
    }

    private static void releaseTarget(
            UUID owner,
            UUID targetUuid
    ) {

        FrozenTarget frozen = FROZEN.get(targetUuid);

        if (frozen == null) {
            return;
        }

        frozen.owners.remove(owner);

        if (!frozen.owners.isEmpty()) {
            return;
        }

        FROZEN.remove(targetUuid);

        LivingEntity target = frozen.entity;

        target.setNoGravity(frozen.originalGravity);

        target.setVelocity(Vec3d.ZERO);
        target.velocityModified = true;

        target.fallDistance = 0.0F;

        if (target instanceof MobEntity mob) {

            mob.setAiDisabled(frozen.originalAI);

            mob.getNavigation().stop();
            mob.setJumping(false);
        }
    }

    private static void releaseAll(
            ServerPlayerEntity player,
            AttackState state
    ) {

        for (UUID uuid : state.frozenTargets) {

            releaseTarget(player.getUuid(), uuid);
        }

        state.frozenTargets.clear();
    }

    private static void spawnThreads(
            ServerPlayerEntity player,
            AttackState state
    ) {

        double progress =
                (double) (state.ticks - WINDUP + 1)
                        / SPIN_DURATION;

        int desiredThreads = Math.min(
                THREAD_COUNT,
                (int) Math.floor(progress * THREAD_COUNT)
        );

        while (state.spawnedThreads < desiredThreads) {

            createThread(
                    player,
                    state,
                    state.spawnedThreads
            );

            state.spawnedThreads++;
        }
    }

    private static void createThread(
            ServerPlayerEntity player,
            AttackState state,
            int index
    ) {

        ServerWorld world = player.getServerWorld();

        var random = world.getRandom();

        double progress =
                (double) index / THREAD_COUNT;

        double angle =
                Math.toRadians(state.startingYaw + 155.0)
                        - progress * Math.toRadians(425.0);

        double radius =
                RADIUS * (0.8 + random.nextDouble() * 0.2);

        double endAngle =
                angle + Math.PI
                        + (random.nextDouble() - 0.5) * 1.2;

        double startHeight =
                0.5 + random.nextDouble() * 1.3;

        double endHeight =
                0.5 + random.nextDouble() * 1.3;

        Vec3d start = state.threadOrigin.add(
                Math.cos(angle) * radius,
                startHeight,
                Math.sin(angle) * radius
        );

        Vec3d end = state.threadOrigin.add(
                Math.cos(endAngle) * radius,
                endHeight,
                Math.sin(endAngle) * radius
        );

        ThreadVisuals.createFixed(
                player,
                start,
                end
        );
    }

    private static void renderSweep(
            ServerPlayerEntity player,
            AttackState state
    ) {

        ServerWorld world = player.getServerWorld();

        double progress =
                (double) (state.ticks - WINDUP + 1)
                        / SPIN_DURATION;

        double angle =
                Math.toRadians(state.startingYaw + 155.0)
                        - progress * Math.toRadians(425.0);

        double height = player.getY() + 1.0;

        for (int i = 0; i < 18; i++) {

            double trailAngle = angle + i * 0.065;

            double radius = RADIUS - i * 0.035;

            double x = player.getX()
                    + Math.cos(trailAngle) * radius;

            double z = player.getZ()
                    + Math.sin(trailAngle) * radius;

            world.spawnParticles(
                    CRIMSON,
                    x,
                    height,
                    z,
                    1,
                    0.025,
                    0.025,
                    0.025,
                    0.0
            );

            if (i % 3 == 0) {

                world.spawnParticles(
                        BRIGHT_CRIMSON,
                        x,
                        height + 0.04,
                        z,
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0
                );
            }
        }
    }

    private static void snap(
            ServerPlayerEntity player,
            AttackState state
    ) {

        ServerWorld world = player.getServerWorld();

        ThreadVisuals.snapFixed(player);

        playSoundAt(
                world,
                state.threadOrigin,
                ModSounds.NEEDLEPOINT_SNAP,
                1.2F,
                1.0F
        );

        for (UUID uuid : state.hitTargets) {

            Entity entity = world.getEntity(uuid);

            if (!(entity instanceof LivingEntity target)
                    || !target.isAlive()
                    || target.isSpectator()
                    || player.isTeammate(target)) {

                continue;
            }

            target.damage(
                    player.getDamageSources().playerAttack(player),
                    SNAP_DAMAGE
            );

            world.spawnParticles(
                    BRIGHT_CRIMSON,
                    target.getX(),
                    target.getBodyY(0.5),
                    target.getZ(),
                    30,
                    0.45,
                    0.5,
                    0.45,
                    0.0
            );
        }
    }

    private static void playSound(
            ServerPlayerEntity player,
            SoundEvent sound,
            float volume,
            float pitch
    ) {

        playSoundAt(
                player.getServerWorld(),
                player.getPos(),
                sound,
                volume,
                pitch
        );
    }

    private static void playSoundAt(
            ServerWorld world,
            Vec3d position,
            SoundEvent sound,
            float volume,
            float pitch
    ) {

        world.playSound(
                null,
                position.x,
                position.y,
                position.z,
                sound,
                SoundCategory.PLAYERS,
                volume,
                pitch
        );
    }

    public static void cancel(ServerPlayerEntity player) {

        AttackState state = ACTIVE.remove(player.getUuid());

        if (state != null) {

            releaseAll(player, state);
        }

        ThreadVisuals.cancelFixed(player);
    }
}