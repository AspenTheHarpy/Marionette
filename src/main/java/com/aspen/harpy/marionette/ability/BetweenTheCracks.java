package com.aspen.harpy.marionette.ability;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class BetweenTheCracks {

    public static final int COOLDOWN = 400;

    private static final double RANGE = 5.0D;
    private static final double STEP = 0.05D;

    private static final DustParticleEffect BLACK =
            new DustParticleEffect(
                    new Vector3f(0.025F, 0.025F, 0.025F),
                    1.2F
            );

    private static final DustParticleEffect WHITE =
            new DustParticleEffect(
                    new Vector3f(1.0F, 1.0F, 1.0F),
                    0.85F
            );

    private BetweenTheCracks() {
    }

    public static boolean activate(ServerPlayerEntity player) {

        if (!player.isAlive()
                || player.isSpectator()
                || player.hasVehicle()
                || player.isSleeping()
                || Possession.isPossessing(player)) {
            return false;
        }

        ServerWorld world = player.getServerWorld();

        Vec3d origin = player.getPos();
        Vec3d direction = player.getRotationVector().normalize();

        Vec3d destination = findDestination(
                player,
                world,
                origin,
                direction
        );

        if (origin.squaredDistanceTo(destination) < 0.0625D) {
            return false;
        }

        spawnFragments(world, origin, player.getHeight());

        player.networkHandler.requestTeleport(
                destination.x,
                destination.y,
                destination.z,
                player.getYaw(),
                player.getPitch()
        );

        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;

        spawnFragments(
                world,
                destination,
                player.getHeight()
        );

        spawnTrail(
                world,
                origin,
                destination,
                player.getHeight()
        );

        playSounds(world, origin, destination);

        return true;
    }

    private static Vec3d findDestination(
            ServerPlayerEntity player,
            ServerWorld world,
            Vec3d origin,
            Vec3d direction
    ) {
        Box originalBox = player.getBoundingBox();

        Vec3d destination = origin;

        int steps = (int) Math.ceil(RANGE / STEP);

        for (int i = 1; i <= steps; i++) {

            double distance = Math.min(i * STEP, RANGE);

            Vec3d offset = direction.multiply(distance);

            Box candidateBox = originalBox.offset(offset);

            if (candidateBox.minY < world.getBottomY()
                    || candidateBox.maxY > world.getTopY()) {
                break;
            }

            if (!world.getWorldBorder().contains(candidateBox)) {
                break;
            }

            if (!world.isSpaceEmpty(player, candidateBox)) {
                break;
            }

            destination = origin.add(offset);
        }

        return destination;
    }

    private static void spawnFragments(
            ServerWorld world,
            Vec3d position,
            float height
    ) {
        for (int i = 0; i < 48; i++) {

            double x = position.x
                    + (world.random.nextDouble() - 0.5D) * 0.8D;

            double y = position.y
                    + world.random.nextDouble() * height;

            double z = position.z
                    + (world.random.nextDouble() - 0.5D) * 0.8D;

            DustParticleEffect particle =
                    world.random.nextBoolean()
                            ? BLACK
                            : WHITE;

            world.spawnParticles(
                    particle,
                    x,
                    y,
                    z,
                    2,
                    0.08D,
                    0.06D,
                    0.08D,
                    0.0D
            );
        }
    }

    private static void spawnTrail(
            ServerWorld world,
            Vec3d origin,
            Vec3d destination,
            float height
    ) {
        double distance = origin.distanceTo(destination);

        int segments = Math.max(
                1,
                (int) Math.ceil(distance * 5.0D)
        );

        for (int i = 1; i < segments; i++) {

            if (world.random.nextFloat() < 0.35F) {
                continue;
            }

            double progress = i / (double) segments;

            Vec3d position = origin.lerp(
                    destination,
                    progress
            ).add(
                    0.0D,
                    height * 0.5D,
                    0.0D
            );

            world.spawnParticles(
                    world.random.nextBoolean()
                            ? BLACK
                            : WHITE,
                    position.x,
                    position.y,
                    position.z,
                    3,
                    0.18D,
                    0.35D,
                    0.18D,
                    0.0D
            );
        }
    }

    private static void playSounds(
            ServerWorld world,
            Vec3d origin,
            Vec3d destination
    ) {
        world.playSound(
                null,
                origin.x,
                origin.y,
                origin.z,
                SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS,
                0.55F,
                0.55F
        );

        world.playSound(
                null,
                destination.x,
                destination.y,
                destination.z,
                SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK,
                SoundCategory.PLAYERS,
                0.7F,
                0.65F
        );
    }
}