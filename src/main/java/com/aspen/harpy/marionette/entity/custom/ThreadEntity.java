
package com.aspen.harpy.marionette.entity.custom;

import com.aspen.harpy.marionette.ability.ThreadTheNeedle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ThreadEntity extends Entity {

    private static final TrackedData<Integer> A =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.INTEGER
            );

    private static final TrackedData<Integer> B =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.INTEGER
            );

    private static final TrackedData<Boolean> FIXED =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.BOOLEAN
            );

    private static final TrackedData<Integer> PHASE =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.INTEGER
            );

    private static final TrackedData<Long> PHASE_START =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.LONG
            );

    private static final TrackedData<Integer> TENSION_DURATION =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.INTEGER
            );

    private static final TrackedData<Float> START_X =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    private static final TrackedData<Float> START_Y =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    private static final TrackedData<Float> START_Z =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    private static final TrackedData<Float> END_X =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    private static final TrackedData<Float> END_Y =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    private static final TrackedData<Float> END_Z =
            DataTracker.registerData(
                    ThreadEntity.class,
                    TrackedDataHandlerRegistry.FLOAT
            );

    public ThreadEntity(
            EntityType<? extends ThreadEntity> type,
            World world
    ) {
        super(type, world);

        noClip = true;
        setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {

        dataTracker.startTracking(A, -1);
        dataTracker.startTracking(B, -1);

        dataTracker.startTracking(FIXED, false);

        dataTracker.startTracking(PHASE, 0);
        dataTracker.startTracking(PHASE_START, 0L);

        dataTracker.startTracking(
                TENSION_DURATION,
                ThreadTheNeedle.SNAP_DELAY
        );

        dataTracker.startTracking(START_X, 0.0F);
        dataTracker.startTracking(START_Y, 0.0F);
        dataTracker.startTracking(START_Z, 0.0F);

        dataTracker.startTracking(END_X, 0.0F);
        dataTracker.startTracking(END_Y, 0.0F);
        dataTracker.startTracking(END_Z, 0.0F);
    }

    public void connect(Entity a, Entity b) {

        dataTracker.set(FIXED, false);

        dataTracker.set(A, a.getId());
        dataTracker.set(B, b.getId());

        setPosition(
                a.getPos()
                        .add(b.getPos())
                        .multiply(0.5)
        );
    }

    public void connect(Vec3d start, Vec3d end) {

        dataTracker.set(FIXED, true);

        dataTracker.set(A, -1);
        dataTracker.set(B, -1);

        setPosition(
                start.add(end).multiply(0.5)
        );

        storeEndpoints(start, end);
    }

    private void storeEndpoints(
            Vec3d start,
            Vec3d end
    ) {

        Vec3d relativeStart = start.subtract(getPos());
        Vec3d relativeEnd = end.subtract(getPos());

        dataTracker.set(START_X, (float) relativeStart.x);
        dataTracker.set(START_Y, (float) relativeStart.y);
        dataTracker.set(START_Z, (float) relativeStart.z);

        dataTracker.set(END_X, (float) relativeEnd.x);
        dataTracker.set(END_Y, (float) relativeEnd.y);
        dataTracker.set(END_Z, (float) relativeEnd.z);
    }

    public boolean isFixed() {
        return dataTracker.get(FIXED);
    }

    public boolean hasStoredEndpoints() {
        return isFixed() || phase() == 2;
    }

    public Entity first() {
        return getWorld().getEntityById(dataTracker.get(A));
    }

    public Entity second() {
        return getWorld().getEntityById(dataTracker.get(B));
    }

    public int phase() {
        return dataTracker.get(PHASE);
    }

    public int getTensionDuration() {
        return Math.max(1, dataTracker.get(TENSION_DURATION));
    }

    public int phaseTime() {

        if (phase() == 0) {
            return 0;
        }

        return (int) Math.max(
                0L,
                getWorld().getTime()
                        - dataTracker.get(PHASE_START)
        );
    }

    public void tension() {
        tension(ThreadTheNeedle.SNAP_DELAY);
    }

    public void tension(int duration) {

        if (isRemoved() || phase() == 2) {
            return;
        }

        dataTracker.set(
                TENSION_DURATION,
                Math.max(1, duration)
        );

        dataTracker.set(
                PHASE_START,
                getWorld().getTime()
        );

        dataTracker.set(PHASE, 1);
    }

    public void snap() {

        if (isRemoved() || phase() == 2) {
            return;
        }

        if (!isFixed()) {

            Entity a = first();
            Entity b = second();

            if (a == null || b == null) {
                discard();
                return;
            }

            Vec3d start = a.getPos()
                    .add(0, a.getHeight() * 0.6, 0);

            Vec3d end = b.getPos()
                    .add(0, b.getHeight() * 0.6, 0);

            storeEndpoints(start, end);
        }

        dataTracker.set(
                PHASE_START,
                getWorld().getTime()
        );

        dataTracker.set(PHASE, 2);
    }

    public Vec3d getSnapStart() {

        return new Vec3d(
                dataTracker.get(START_X),
                dataTracker.get(START_Y),
                dataTracker.get(START_Z)
        );
    }

    public Vec3d getSnapEnd() {

        return new Vec3d(
                dataTracker.get(END_X),
                dataTracker.get(END_Y),
                dataTracker.get(END_Z)
        );
    }

    @Override
    public void tick() {

        super.tick();

        if (getWorld().isClient) {
            return;
        }

        // Snapped threads remain briefly for their break animation.
        if (phase() == 2) {

            if (phaseTime() >= ThreadTheNeedle.BREAK_DURATION) {
                discard();
            }

            return;
        }

        // Fixed threads do not need entity endpoints.
        if (isFixed()) {
            return;
        }

        Entity a = first();
        Entity b = second();

        // Remove the thread if either connected entity is gone.
        if (a == null
                || b == null
                || a.isRemoved()
                || b.isRemoved()) {

            discard();
            return;
        }

        // Keep the thread positioned between its endpoints.
        Vec3d midpoint = a.getPos()
                .add(b.getPos())
                .multiply(0.5);

        if (getPos().squaredDistanceTo(midpoint) > 0.000001) {
            setPosition(midpoint);
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        discard();
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
