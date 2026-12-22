package com.aspen.harpy.marionette.entity.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.UUID;

public class UnderstudyEntity extends Entity {

    private static final TrackedData<Optional<UUID>> OWNER =
            DataTracker.registerData(
                    UnderstudyEntity.class,
                    TrackedDataHandlerRegistry.OPTIONAL_UUID
            );

    private static final int LIFETIME = 160;
    private static final double RUN_SPEED = 0.28D;

    private int lifetime;
    private double verticalVelocity;

    public UnderstudyEntity(
            EntityType<? extends UnderstudyEntity> type,
            World world
    ) {
        super(type, world);
        setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        dataTracker.startTracking(
                OWNER,
                Optional.empty()
        );
    }

    public void initialize(ServerPlayerEntity owner) {

        dataTracker.set(
                OWNER,
                Optional.of(owner.getUuid())
        );

        refreshPositionAndAngles(
                owner.getX(),
                owner.getY(),
                owner.getZ(),
                owner.getYaw(),
                0.0F
        );

        setCustomName(owner.getDisplayName());
        setCustomNameVisible(false);
    }

    public UUID getOwnerUuid() {
        return dataTracker.get(OWNER).orElse(null);
    }

    @Override
    public void tick() {
        super.tick();

        if (getWorld().isClient) {
            return;
        }

        lifetime++;

        if (lifetime >= LIFETIME) {
            disappear();
            return;
        }

        Vec3d direction = Vec3d.fromPolar(
                0.0F,
                getYaw()
        );

        if (isOnGround()) {
            verticalVelocity = 0.0D;
        }

        verticalVelocity = Math.max(
                -3.0D,
                verticalVelocity - 0.08D
        );

        move(
                MovementType.SELF,
                new Vec3d(
                        direction.x * RUN_SPEED,
                        verticalVelocity,
                        direction.z * RUN_SPEED
                )
        );

        if (horizontalCollision && isOnGround()) {
            verticalVelocity = 0.42D;
        }

        if (isOnGround() && verticalVelocity < 0.0D) {
            verticalVelocity = 0.0D;
        }

        fallDistance = 0.0F;
    }

    @Override
    public boolean canHit() {
        return !isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean damage(
            DamageSource source,
            float amount
    ) {
        if (getWorld().isClient || isRemoved()) {
            return false;
        }

        if (amount <= 0.0F) {
            return false;
        }

        disappear();

        return true;
    }

    public void disappear() {

        if (isRemoved()) {
            return;
        }

        if (getWorld() instanceof ServerWorld world) {

            world.spawnParticles(
                    ParticleTypes.LARGE_SMOKE,
                    getX(),
                    getY() + 0.9D,
                    getZ(),
                    24,
                    0.3D,
                    0.6D,
                    0.3D,
                    0.04D
            );

            world.playSound(
                    null,
                    getX(),
                    getY(),
                    getZ(),
                    SoundEvents.BLOCK_DECORATED_POT_BREAK,
                    SoundCategory.PLAYERS,
                    0.8F,
                    1.2F
            );
        }

        discard();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {

        if (nbt.containsUuid("Owner")) {
            dataTracker.set(
                    OWNER,
                    Optional.of(nbt.getUuid("Owner"))
            );
        }

        lifetime = nbt.getInt("Lifetime");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {

        UUID owner = getOwnerUuid();

        if (owner != null) {
            nbt.putUuid("Owner", owner);
        }

        nbt.putInt("Lifetime", lifetime);
    }
}
