package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class PorcelainMaskItem extends TrinketItem {

    private final MaskType type;

    public PorcelainMaskItem(
            MaskType type,
            Settings settings
    ) {
        super(settings);
        this.type = type;
    }

    public MaskType getType() {
        return type;
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier> getModifiers(
            ItemStack stack,
            SlotReference slot,
            LivingEntity entity,
            UUID uuid
    ) {
        Multimap<EntityAttribute, EntityAttributeModifier> modifiers =
                super.getModifiers(stack, slot, entity, uuid);

        PorcelainMaskAbilities.addModifiers(
                type,
                modifiers,
                uuid
        );

        return modifiers;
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

        if (world.isClient
                || PorcelainMaskAbilities.getMaximumCooldown(type) <= 0) {
            return;
        }

        int cooldown =
                PorcelainMaskAbilities.getCooldown(stack);

        if (cooldown > 0) {
            PorcelainMaskAbilities.setCooldown(
                    stack,
                    cooldown - 1
            );
        }
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return PorcelainMaskAbilities.getMaximumCooldown(type) > 0
                && PorcelainMaskAbilities.getCooldown(stack) > 0;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {

        int maximumCooldown =
                PorcelainMaskAbilities.getMaximumCooldown(type);

        if (maximumCooldown <= 0) {
            return 13;
        }

        float progress = 1.0F -
                PorcelainMaskAbilities.getCooldown(stack)
                        / (float) maximumCooldown;

        return MathHelper.clamp(
                Math.round(progress * 13.0F),
                0,
                13
        );
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0xD62D50;
    }

    @Override
    public boolean allowNbtUpdateAnimation(
            PlayerEntity player,
            net.minecraft.util.Hand hand,
            ItemStack oldStack,
            ItemStack newStack
    ) {
        return false;
    }

    @Override
    public void appendTooltip(
            ItemStack stack,
            World world,
            List<Text> tooltip,
            TooltipContext context
    ) {
        super.appendTooltip(
                stack,
                world,
                tooltip,
                context
        );

        PorcelainMaskAbilities.appendTooltip(
                type,
                tooltip
        );

        if (type == MaskType.SPLIT) {
            PorcelainMaskAbilities.appendSplitTooltip(
                    stack,
                    tooltip
            );
        }
    }

    public enum MaskType {
        BLANK,
        SPLIT,
        COMEDY,
        GASTER,
        HORROR,
        SILENCE,
        FOLLY,
        MARIONETTE,
        WEIRDER
    }
}