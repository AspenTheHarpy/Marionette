
package com.aspen.harpy.marionette.entity.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.UUID;

public class MarionetteEntity extends PathAwareEntity {

    private UUID ownerUuid;
    private int retargetCooldown;
    private int recallTimer;

    public MarionetteEntity(
            EntityType<? extends PathAwareEntity> entityType,
            World world
    ) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createMarionetteAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 6.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 1.0D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D)
                .add(EntityAttributes.GENERIC_ATTACK_SPEED, 2.0D);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.25D, true));

        // Follow when farther than 16 blocks; stop within 3 blocks.
        goalSelector.add(2, new FollowOwnerGoal(this, 1.15D, 16.0D, 3.0D));

        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        goalSelector.add(4, new WanderAroundFarGoal(this, 0.8D));
    }

    public void setOwner(PlayerEntity owner) {
        ownerUuid = owner.getUuid();
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public PlayerEntity getOwner() {
        if (ownerUuid == null || getWorld().isClient) {
            return null;
        }

        return getWorld().getPlayerByUuid(ownerUuid);
    }

    public void beginRecall(int ticks) {
        recallTimer = Math.max(1, ticks);
        setTarget(null);
        getNavigation().stop();
    }

    public boolean isBeingRecalled() {
        return recallTimer > 0;
    }

    @Override
    public void tick() {
        if (!getWorld().isClient && recallTimer > 0) {
            recallTimer--;

            if (recallTimer <= 0) {
                discard();
                return;
            }
        }

        super.tick();

        if (getWorld().isClient || !isAlive() || recallTimer > 0) {
            return;
        }

        if (retargetCooldown > 0) {
            retargetCooldown--;
        }

        if (retargetCooldown <= 0) {
            retargetCooldown = 5;
            updateOwnerTarget();
        }

        PlayerEntity owner = getOwner();

        if (owner == null || !owner.isAlive()) {
            setTarget(null);
        }
    }

    private void updateOwnerTarget() {
        PlayerEntity owner = getOwner();

        if (owner == null || !owner.isAlive()) {
            setTarget(null);
            return;
        }

        LivingEntity target = owner.getAttacking();

        if (!isValidTarget(target, owner)) {
            target = owner.getAttacker();
        }

        if (!isValidTarget(target, owner)) {
            setTarget(null);
            return;
        }

        if (getTarget() != target) {
            setTarget(target);
        }
    }

    private boolean isValidTarget(LivingEntity target, PlayerEntity owner) {
        return target != null
                && target.isAlive()
                && !target.isRemoved()
                && target != owner
                && target != this
                && target.getWorld() == getWorld()
                && !target.isSpectator()
                && !isFriendlyMarionette(target);
    }

    private boolean isFriendlyMarionette(LivingEntity target) {
        if (!(target instanceof MarionetteEntity marionette)) {
            return false;
        }

        return ownerUuid != null
                && ownerUuid.equals(marionette.getOwnerUuid());
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (!(target instanceof LivingEntity livingTarget)) {
            return false;
        }

        PlayerEntity owner = getOwner();

        if (livingTarget == owner || isFriendlyMarionette(livingTarget)) {
            return false;
        }

        return super.tryAttack(target);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);

        if (ownerUuid != null) {
            nbt.putUuid("MarionetteOwner", ownerUuid);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);

        if (nbt.containsUuid("MarionetteOwner")) {
            ownerUuid = nbt.getUuid("MarionetteOwner");
        }
    }

    private static class FollowOwnerGoal extends Goal {

        private final MarionetteEntity marionette;
        private final double speed;
        private final double startDistance;
        private final double stopDistance;

        private PlayerEntity owner;

        public FollowOwnerGoal(
                MarionetteEntity marionette,
                double speed,
                double startDistance,
                double stopDistance
        ) {
            this.marionette = marionette;
            this.speed = speed;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;

            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            owner = marionette.getOwner();

            return owner != null
                    && owner.isAlive()
                    && marionette.squaredDistanceTo(owner)
                    >= startDistance * startDistance;
        }

        @Override
        public boolean shouldContinue() {
            return owner != null
                    && owner.isAlive()
                    && !marionette.isBeingRecalled()
                    && marionette.squaredDistanceTo(owner)
                    > stopDistance * stopDistance;
        }

        @Override
        public void start() {
            if (owner != null) {
                marionette.getNavigation().startMovingTo(owner, speed);
            }
        }

        @Override
        public void tick() {
            if (owner == null) {
                return;
            }

            marionette.getLookControl().lookAt(owner, 30.0F, 30.0F);

            if (marionette.squaredDistanceTo(owner)
                    > stopDistance * stopDistance) {
                marionette.getNavigation().startMovingTo(owner, speed);
            }
        }

        @Override
        public void stop() {
            owner = null;
            marionette.getNavigation().stop();
        }
    }
}
