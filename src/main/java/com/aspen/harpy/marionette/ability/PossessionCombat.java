
package com.aspen.harpy.marionette.ability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.WeakHashMap;

public final class PossessionCombat {

    private static final int IRON_GOLEM_COOLDOWN = 20;
    private static final int SNOW_GOLEM_COOLDOWN = 10;

    private static final double IRON_GOLEM_RANGE = 3.5;
    private static final double IRON_GOLEM_DAMAGE = 6.0;

    private static final Map<MobEntity, Long> COOLDOWNS =
            new WeakHashMap<>();

    private static final Map<MobEntity, Boolean> ATTACKING =
            new WeakHashMap<>();

    private PossessionCombat() {}

    public static void attack(ServerPlayerEntity player) {

        MobEntity target = Possession.getTarget(player);

        if (target == null
                || !player.isAlive()
                || !target.isAlive()
                || target.isRemoved()
                || target.getWorld() != player.getWorld()) {
            return;
        }

        // Prevent recursive attacks from the same puppet.
        if (ATTACKING.getOrDefault(target, false)) {
            return;
        }

        long time = target.getWorld().getTime();

        if (time < COOLDOWNS.getOrDefault(target, 0L)) {
            return;
        }

        if (!(target instanceof IronGolemEntity)
                && !(target instanceof SnowGolemEntity)) {
            return;
        }

        ATTACKING.put(target, true);

        try {

            if (target instanceof IronGolemEntity golem) {

                COOLDOWNS.put(
                        target,
                        time + IRON_GOLEM_COOLDOWN
                );

                attackAsIronGolem(golem, player);

            } else if (target instanceof SnowGolemEntity golem) {

                COOLDOWNS.put(
                        target,
                        time + SNOW_GOLEM_COOLDOWN
                );

                attackAsSnowGolem(golem);
            }

        } finally {
            ATTACKING.remove(target);
        }
    }

    private static void attackAsIronGolem(
            IronGolemEntity golem,
            ServerPlayerEntity player
    ) {

        LivingEntity victim = findVictim(golem, player);

        if (victim == null) {
            playIronGolemAttack(golem);
            return;
        }

        EntityAttributeInstance attribute =
                golem.getAttributeInstance(
                        EntityAttributes.GENERIC_ATTACK_DAMAGE
                );

        if (attribute == null) {
            return;
        }

        double originalDamage = attribute.getBaseValue();

        try {

            attribute.setBaseValue(IRON_GOLEM_DAMAGE);

            if (!isValidVictim(victim, golem, player)) {
                return;
            }

            boolean success = golem.tryAttack(victim);

            System.out.println(
                    "[Marionette] Iron golem attacked "
                            + victim.getName().getString()
                            + " | Success: "
                            + success
            );

        } finally {
            attribute.setBaseValue(originalDamage);
        }
    }

    private static LivingEntity findVictim(
            IronGolemEntity golem,
            ServerPlayerEntity player
    ) {

        Vec3d start = golem.getEyePos();
        Vec3d direction = golem.getRotationVec(1.0F);

        Vec3d end = start.add(
                direction.multiply(IRON_GOLEM_RANGE)
        );

        HitResult blockHit = golem.raycast(
                IRON_GOLEM_RANGE,
                1.0F,
                false
        );

        if (blockHit.getType() == HitResult.Type.BLOCK) {
            end = blockHit.getPos();
        }

        Box searchBox = golem.getBoundingBox()
                .stretch(direction.multiply(IRON_GOLEM_RANGE))
                .expand(1.0);

        EntityHitResult hit = ProjectileUtil.raycast(
                golem,
                start,
                end,
                searchBox,
                entity -> isValidVictim(entity, golem, player),
                start.squaredDistanceTo(end)
        );

        if (hit != null
                && hit.getEntity() instanceof LivingEntity living
                && isValidVictim(living, golem, player)) {

            return living;
        }

        Vec3d forward = new Vec3d(
                direction.x,
                0.0,
                direction.z
        );

        if (forward.lengthSquared() < 0.0001) {
            return null;
        }

        forward = forward.normalize();

        LivingEntity closest = null;

        double closestDistance =
                IRON_GOLEM_RANGE * IRON_GOLEM_RANGE;

        for (LivingEntity living :
                golem.getWorld().getEntitiesByClass(
                        LivingEntity.class,
                        golem.getBoundingBox().expand(
                                IRON_GOLEM_RANGE,
                                1.0,
                                IRON_GOLEM_RANGE
                        ),
                        entity -> isValidVictim(entity, golem, player)
                )) {

            Vec3d offset = living.getPos()
                    .subtract(golem.getPos());

            double distance = offset.lengthSquared();

            if (distance > closestDistance) {
                continue;
            }

            Vec3d horizontal = new Vec3d(
                    offset.x,
                    0.0,
                    offset.z
            );

            if (horizontal.lengthSquared() < 0.0001) {
                continue;
            }

            horizontal = horizontal.normalize();

            if (forward.dotProduct(horizontal) < 0.65) {
                continue;
            }

            if (!golem.canSee(living)) {
                continue;
            }

            closest = living;
            closestDistance = distance;
        }

        return closest;
    }

    private static boolean isValidVictim(
            Entity entity,
            IronGolemEntity golem,
            ServerPlayerEntity player
    ) {

        if (!(entity instanceof LivingEntity living)) {
            return false;
        }

        if (living == player || living == golem) {
            return false;
        }

        if (living.getUuid().equals(player.getUuid())
                || living.getUuid().equals(golem.getUuid())) {
            return false;
        }

        return living.isAlive()
                && !living.isRemoved()
                && !living.isSpectator()
                && living.canHit()
                && living.getWorld() == golem.getWorld();
    }

    private static void playIronGolemAttack(
            IronGolemEntity golem
    ) {

        golem.getWorld().sendEntityStatus(
                golem,
                (byte) 4
        );

        golem.getWorld().playSound(
                null,
                golem.getX(),
                golem.getY(),
                golem.getZ(),
                SoundEvents.ENTITY_IRON_GOLEM_ATTACK,
                SoundCategory.NEUTRAL,
                1.0F,
                1.0F
        );
    }

    private static void attackAsSnowGolem(
            SnowGolemEntity golem
    ) {

        SnowballEntity snowball = new SnowballEntity(
                golem.getWorld(),
                golem
        );

        snowball.setPosition(
                golem.getX(),
                golem.getEyeY() - 0.1,
                golem.getZ()
        );

        snowball.setVelocity(
                golem,
                golem.getPitch(),
                golem.getYaw(),
                0.0F,
                1.6F,
                0.5F
        );

        boolean spawned = golem.getWorld().spawnEntity(snowball);

        if (spawned) {

            golem.getWorld().playSound(
                    null,
                    golem.getX(),
                    golem.getY(),
                    golem.getZ(),
                    SoundEvents.ENTITY_SNOW_GOLEM_SHOOT,
                    SoundCategory.NEUTRAL,
                    1.0F,
                    1.0F
            );
        }

        System.out.println(
                "[Marionette] Snowball spawned: " + spawned
        );
    }
}
