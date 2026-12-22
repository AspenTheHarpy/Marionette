
package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.entity.ModEntities;
import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;
import com.aspen.harpy.marionette.entity.custom.ThreadEntity;
import com.aspen.harpy.marionette.sound.ModSounds;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class PuppeteersStaffItem extends Item {

    private static final int MAX_PUPPETS = 20;
    private static final int MIN_SUMMON = 5;
    private static final int MAX_SUMMON = 20;

    private static final int COOLDOWN = 100;
    private static final int SUMMON_TENSION = 4;
    private static final int RECALL_TENSION = 6;

    private static final String STAFF_COOLDOWN_KEY = "StaffCooldown";

    public PuppeteersStaffItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(
            World world,
            PlayerEntity user,
            Hand hand
    ) {

        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient) {
            return TypedActionResult.success(stack, true);
        }

        if (!(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.pass(stack);
        }

        if (user.isSneaking()) {
            recallMarionettes(serverWorld, user, stack);
        } else {
            summonMarionettes(serverWorld, user, stack);
        }

        return TypedActionResult.success(stack, true);
    }

    private void summonMarionettes(
            ServerWorld world,
            PlayerEntity user,
            ItemStack stack
    ) {

        List<MarionetteEntity> owned =
                getOwnedMarionettes(world, user);

        int availableSlots = MAX_PUPPETS - owned.size();

        if (availableSlots <= 0) {
            return;
        }

        int requested = MIN_SUMMON
                + world.getRandom().nextInt(
                MAX_SUMMON - MIN_SUMMON + 1
        );

        int amount = Math.min(requested, availableSlots);
        int summoned = 0;

        for (int i = 0; i < amount; i++) {

            if (spawnMarionette(world, user)) {
                summoned++;
            }
        }

        if (summoned <= 0) {
            return;
        }

        startCooldown(stack);

        world.playSound(
                null,
                user.getBlockPos(),
                ModSounds.ABILITY_READY,
                SoundCategory.PLAYERS,
                1.0F,
                0.85F
        );

        // Strings Attached is now controlled by the
        // persistent client-side sound system.
    }

    private boolean spawnMarionette(
            ServerWorld world,
            PlayerEntity user
    ) {

        MarionetteEntity marionette =
                ModEntities.MARIONETTE.create(world);

        if (marionette == null) {
            return false;
        }

        BlockPos spawnPos = findSpawnPosition(world, user);

        if (spawnPos == null) {
            return false;
        }

        marionette.setOwner(user);

        marionette.refreshPositionAndAngles(
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5,
                world.getRandom().nextFloat() * 360.0F,
                0.0F
        );

        if (!world.isSpaceEmpty(marionette)) {
            return false;
        }

        if (!world.spawnEntity(marionette)) {
            return false;
        }

        createThread(
                world,
                user,
                marionette,
                SUMMON_TENSION
        );

        return true;
    }

    private BlockPos findSpawnPosition(
            ServerWorld world,
            PlayerEntity user
    ) {

        for (int attempt = 0; attempt < 12; attempt++) {

            int offsetX = world.getRandom().nextBetween(-4, 4);
            int offsetZ = world.getRandom().nextBetween(-4, 4);

            if (offsetX == 0 && offsetZ == 0) {
                continue;
            }

            BlockPos candidate = user.getBlockPos().add(
                    offsetX,
                    0,
                    offsetZ
            );

            BlockPos top = world.getTopPosition(
                    Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                    candidate
            );

            if (!world.getBlockState(top.down())
                    .isSolidBlock(world, top.down())) {
                continue;
            }

            return top;
        }

        return null;
    }

    private void recallMarionettes(
            ServerWorld world,
            PlayerEntity user,
            ItemStack stack
    ) {

        List<MarionetteEntity> owned =
                getOwnedMarionettes(world, user);

        if (owned.isEmpty()) {
            return;
        }

        int recalled = 0;

        for (MarionetteEntity marionette : owned) {

            if (!marionette.isAlive()
                    || marionette.isBeingRecalled()) {
                continue;
            }

            createThread(
                    world,
                    user,
                    marionette,
                    RECALL_TENSION
            );

            marionette.beginRecall(RECALL_TENSION);

            recalled++;
        }

        if (recalled <= 0) {
            return;
        }

        startCooldown(stack);

        // Do not stop the loop here.
        // It stops when the final Marionette disappears.
    }

    private void startCooldown(ItemStack stack) {

        stack.getOrCreateNbt().putInt(
                STAFF_COOLDOWN_KEY,
                COOLDOWN
        );
    }

    private List<MarionetteEntity> getOwnedMarionettes(
            ServerWorld world,
            PlayerEntity user
    ) {

        UUID ownerUuid = user.getUuid();

        return world.getEntitiesByType(
                TypeFilter.instanceOf(MarionetteEntity.class),
                user.getBoundingBox().expand(128.0),
                marionette -> ownerUuid.equals(
                        marionette.getOwnerUuid()
                )
        );
    }

    private void createThread(
            ServerWorld world,
            PlayerEntity user,
            MarionetteEntity marionette,
            int tension
    ) {

        ThreadEntity thread = ModEntities.THREAD.create(world);

        if (thread == null) {
            return;
        }

        thread.connect(user, marionette);
        thread.tension(tension);

        world.spawnEntity(thread);
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {

        return stack.hasNbt()
                && stack.getNbt().getInt(STAFF_COOLDOWN_KEY) > 0;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {

        int remaining = stack.getOrCreateNbt()
                .getInt(STAFF_COOLDOWN_KEY);

        remaining = Math.max(
                0,
                Math.min(COOLDOWN, remaining)
        );

        return Math.round(
                (COOLDOWN - remaining) * 13.0F / COOLDOWN
        );
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0xD62D50;
    }

    @Override
    public boolean allowNbtUpdateAnimation(
            PlayerEntity player,
            Hand hand,
            ItemStack oldStack,
            ItemStack newStack
    ) {
        return false;
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            World world,
            Entity entity,
            int slot,
            boolean selected
    ) {

        super.inventoryTick(
                stack,
                world,
                entity,
                slot,
                selected
        );

        if (world.isClient || !stack.hasNbt()) {
            return;
        }

        int remaining = stack.getNbt()
                .getInt(STAFF_COOLDOWN_KEY);

        if (remaining > 0) {
            stack.getNbt().putInt(
                    STAFF_COOLDOWN_KEY,
                    remaining - 1
            );
        }
    }
}
