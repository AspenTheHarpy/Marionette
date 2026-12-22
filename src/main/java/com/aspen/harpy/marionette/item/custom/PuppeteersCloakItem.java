package com.aspen.harpy.marionette.item.custom;

import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

public class PuppeteersCloakItem extends TrinketItem {

    private static final String HOOD_KEY = "HoodUp";

    public PuppeteersCloakItem(Settings settings) {
        super(settings);
    }

    public static boolean isHoodUp(ItemStack stack) {
        return stack.hasNbt()
                && stack.getNbt().getBoolean(HOOD_KEY);
    }

    public static void setHoodUp(ItemStack stack, boolean hoodUp) {
        stack.getOrCreateNbt().putBoolean(HOOD_KEY, hoodUp);
    }

    public static void toggleHood(ItemStack stack) {
        setHoodUp(stack, !isHoodUp(stack));
    }

    @Override
    public void appendTooltip(
            ItemStack stack,
            World world,
            List<Text> tooltip,
            TooltipContext context
    ) {
        super.appendTooltip(stack, world, tooltip, context);

        boolean hoodUp = isHoodUp(stack);

        tooltip.add(Text.translatable(
                "tooltip.marionette.cloak.hood"
        ).formatted(Formatting.GRAY).append(
                Text.translatable(
                        hoodUp
                                ? "tooltip.marionette.cloak.up"
                                : "tooltip.marionette.cloak.down"
                ).formatted(
                        hoodUp
                                ? Formatting.GREEN
                                : Formatting.RED
                )
        ));

        tooltip.add(Text.translatable(
                "tooltip.marionette.cloak.toggle"
        ).formatted(
                Formatting.DARK_GRAY,
                Formatting.ITALIC
        ));
    }
}