package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.minecraft.entity.ai.NoPenaltyTargeting;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.List;

public final class StageFright {

    public static final int COOLDOWN = 600;

    private static final double FEAR_RADIUS = 4.0D;
    private static final double SHRIEK_RADIUS = 8.0D;
    private static final double FLEE_SPEED = 1.4D;

    private static final int DARKNESS_DURATION = 60;

    private static final DustParticleEffect SCARLET =
            new DustParticleEffect(
                    new Vector3f(0.55F, 0.015F, 0.04F),
                    1.4F
            );

    private StageFright() {
    }

    public static void tick(ServerPlayerEntity player) {

        if (!player.isAlive()
                || player.isSpectator()
                || Possession.isPossessing(player)
                || !PorcelainMaskAbilities.hasHorror(player)) {
            return;
        }

        ServerWorld world = player.getServerWorld();

        List<HostileEntity> mobs =
                world.getEntitiesByClass(
                        HostileEntity.class,
                        player.getBoundingBox().expand(FEAR_RADIUS),
                        mob -> canFrighten(mob)
                                && mob.squaredDistanceTo(player)
                                <= FEAR_RADIUS * FEAR_RADIUS
                );

        for (HostileEntity mob : mobs) {

            mob.setTarget(null);

            if (world.getTime() % 5 != 0) {
                continue;
            }

            Vec3d destination = NoPenaltyTargeting.findFrom(
                    mob,
                    8,
                    4,
                    player.getPos()
            );

            if (destination == null) {
                continue;
            }

            mob.getNavigation().startMovingTo(
                    destination.x,
                    destination.y,
                    destination.z,
                    FLEE_SPEED
            );
        }
    }

    private static boolean canFrighten(HostileEntity mob) {

        return mob.isAlive()
                && !mob.isAiDisabled()
                && !(mob instanceof WitherEntity)
                && !(mob instanceof WardenEntity);
    }

    public static boolean activate(ServerPlayerEntity player) {

        if (!player.isAlive()
                || player.isSpectator()
                || Possession.isPossessing(player)
                || !PorcelainMaskAbilities.hasHorror(player)) {
            return false;
        }

        ServerWorld world = player.getServerWorld();

        List<ServerPlayerEntity> targets =
                world.getEntitiesByClass(
                        ServerPlayerEntity.class,
                        player.getBoundingBox().expand(SHRIEK_RADIUS),
                        target -> target != player
                                && target.isAlive()
                                && !target.isSpectator()
                                && target.squaredDistanceTo(player)
                                <= SHRIEK_RADIUS * SHRIEK_RADIUS
                );

        for (ServerPlayerEntity target : targets) {

            target.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.DARKNESS,
                            DARKNESS_DURATION,
                            0,
                            false,
                            false,
                            true
                    ),
                    player
            );
        }

        playShriek(player);
        spawnShriekParticles(player);

        return true;
    }

    private static void playShriek(
            ServerPlayerEntity player
    ) {
        ServerWorld world = player.getServerWorld();

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_WARDEN_ROAR,
                SoundCategory.PLAYERS,
                1.5F,
                1.25F
        );

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_ENDERMAN_SCREAM,
                SoundCategory.PLAYERS,
                0.85F,
                0.65F
        );
    }

    private static void spawnShriekParticles(
            ServerPlayerEntity player
    ) {
        ServerWorld world = player.getServerWorld();

        Vec3d origin = player.getPos().add(
                0.0D,
                player.getHeight() * 0.5D,
                0.0D
        );

        for (int ring = 1; ring <= 4; ring++) {

            double radius = ring * 2.0D;

            int points = ring * 16;

            for (int i = 0; i < points; i++) {

                double angle =
                        Math.PI * 2.0D * i / points;

                double x = origin.x
                        + Math.cos(angle) * radius;

                double z = origin.z
                        + Math.sin(angle) * radius;

                double y = origin.y
                        + (world.random.nextDouble() - 0.5D)
                        * 0.65D;

                world.spawnParticles(
                        SCARLET,
                        x,
                        y,
                        z,
                        2,
                        0.08D,
                        0.12D,
                        0.08D,
                        0.0D
                );

                if (world.random.nextFloat() < 0.35F) {

                    world.spawnParticles(
                            ParticleTypes.LARGE_SMOKE,
                            x,
                            y,
                            z,
                            1,
                            0.1D,
                            0.15D,
                            0.1D,
                            0.025D
                    );
                }
            }
        }

        world.spawnParticles(
                ParticleTypes.LARGE_SMOKE,
                origin.x,
                origin.y,
                origin.z,
                24,
                0.4D,
                0.65D,
                0.4D,
                0.05D
        );
    }
}