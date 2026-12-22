package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.ability.TheFinalCut;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ThreadweaverItem extends SwordItem {

    private static final int COOLDOWN = TheFinalCut.COOLDOWN;

    private static final String COOLDOWN_KEY =
            "ThreadweaverCooldown";

    private final Multimap<EntityAttribute, EntityAttributeModifier>
            modifiers;

    public ThreadweaverItem(
            ToolMaterial material,
            Settings settings
    ) {

        super(material, 0, -3.0F, settings);

        ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier>
                builder = ImmutableMultimap.builder();

        builder.put(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(
                        ATTACK_DAMAGE_MODIFIER_ID,
                        "Weapon modifier",
                        9.0,
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        builder.put(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(
                        ATTACK_SPEED_MODIFIER_ID,
                        "Weapon modifier",
                        -3.0,
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        this.modifiers = builder.build();
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier>
    getAttributeModifiers(EquipmentSlot slot) {

        return slot == EquipmentSlot.MAINHAND
                ? this.modifiers
                : super.getAttributeModifiers(slot);
    }

    private int getCooldown(ItemStack stack) {

        if (!stack.hasNbt()) {
            return 0;
        }

        return stack.getNbt().getInt(COOLDOWN_KEY);
    }

    private void setCooldown(ItemStack stack, int cooldown) {

        if (cooldown <= 0) {

            stack.removeSubNbt(COOLDOWN_KEY);

            return;
        }

        stack.getOrCreateNbt().putInt(
                COOLDOWN_KEY,
                cooldown
        );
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

        return MathHelper.clamp(
                Math.round(
                        13.0F * (
                                1.0F
                                        - (float) getCooldown(stack)
                                        / COOLDOWN
                        )
                ),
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
            Hand hand,
            ItemStack oldStack,
            ItemStack newStack
    ) {

        return false;
    }

    @Override
    public TypedActionResult<ItemStack> use(
            World world,
            PlayerEntity user,
            Hand hand
    ) {

        ItemStack stack = user.getStackInHand(hand);

        if (hand != Hand.MAIN_HAND) {

            return TypedActionResult.pass(stack);
        }

        if (getCooldown(stack) > 0) {

            return TypedActionResult.fail(stack);
        }

        if (!world.isClient
                && user instanceof ServerPlayerEntity player) {

            if (!TheFinalCut.start(player)) {

                return TypedActionResult.fail(stack);
            }

            setCooldown(stack, COOLDOWN);
        }

        return TypedActionResult.success(
                stack,
                world.isClient
        );
    }
}