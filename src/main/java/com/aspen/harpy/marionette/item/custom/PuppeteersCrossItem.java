package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.ability.Possession;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class PuppeteersCrossItem extends Item {

    public PuppeteersCrossItem(Settings settings) {
        super(settings);
    }

    public static boolean canPossess(LivingEntity target) {

        if (!(target instanceof MobEntity)) {
            return false;
        }

        if (target instanceof Monster || !target.isAlive()) {
            return false;
        }

        if (target instanceof IronGolemEntity
                || target instanceof SnowGolemEntity) {
            return true;
        }

        SpawnGroup group = target.getType().getSpawnGroup();

        return switch (group) {
            case CREATURE,
                 AMBIENT,
                 WATER_CREATURE,
                 WATER_AMBIENT,
                 UNDERGROUND_WATER_CREATURE,
                 AXOLOTLS -> true;

            default -> false;
        };
    }

    @Override
    public ActionResult useOnEntity(
            ItemStack stack,
            PlayerEntity user,
            LivingEntity entity,
            Hand hand
    ) {

        if (!canPossess(entity)) {
            return ActionResult.PASS;
        }

        if (user instanceof ServerPlayerEntity player
                && entity instanceof MobEntity target) {

            if (!Possession.start(player, target)) {
                return ActionResult.FAIL;
            }
        }

        return ActionResult.success(user.getWorld().isClient);
    }
}