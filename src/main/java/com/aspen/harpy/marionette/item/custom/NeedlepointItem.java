package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.ability.ThreadTheNeedle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class NeedlepointItem extends SwordItem {

    private static final int COOLDOWN = 100;
    private static final String COOLDOWN_KEY = "NeedlepointCooldown";

    private static final double TARGET_RANGE = 8.0;
    private static final double BOUNCE_RANGE = 10.0;

    public NeedlepointItem(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }

    private int getCooldown(ItemStack stack) {
        return stack.getOrCreateNbt().getInt(COOLDOWN_KEY);
    }

    private void setCooldown(ItemStack stack, int cooldown) {
        stack.getOrCreateNbt().putInt(COOLDOWN_KEY, cooldown);
    }

    private LivingEntity findTarget(PlayerEntity user) {
        Vec3d start = user.getEyePos();
        Vec3d direction = user.getRotationVec(1.0f);
        Vec3d end = start.add(direction.multiply(TARGET_RANGE));

        HitResult blockHit = user.raycast(TARGET_RANGE, 1.0f, false);

        if (blockHit.getType() == HitResult.Type.BLOCK) {
            end = blockHit.getPos();
        }

        Box searchBox = user.getBoundingBox()
                .stretch(direction.multiply(TARGET_RANGE))
                .expand(1.0);

        EntityHitResult hit = ProjectileUtil.raycast(
                user,
                start,
                end,
                searchBox,
                entity -> entity instanceof LivingEntity
                        && entity.isAlive()
                        && !entity.isSpectator(),
                start.squaredDistanceTo(end)
        );

        if (hit != null && hit.getEntity() instanceof LivingEntity target) {
            return target;
        }

        return null;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);

        if (!world.isClient) {
            int cooldown = getCooldown(stack);

            if (cooldown > 0) {
                setCooldown(stack, cooldown - 1);
            }
        }
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return getCooldown(stack) > 0;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return Math.round(13.0f * (1.0f - (float) getCooldown(stack) / COOLDOWN));
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0xD62D50;
    }

    @Override
    public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (getCooldown(stack) > 0 || ThreadTheNeedle.isActive(user)) {
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient) {
            LivingEntity target = findTarget(user);

            if (target == null) {
                return TypedActionResult.fail(stack);
            }

            ThreadTheNeedle.startLunge(user, target);

            setCooldown(stack, COOLDOWN);
        }

        return TypedActionResult.success(stack, world.isClient);
    }
}