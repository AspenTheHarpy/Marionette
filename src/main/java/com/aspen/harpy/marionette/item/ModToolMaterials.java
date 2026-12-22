package com.aspen.harpy.marionette.item;

import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;

import static com.aspen.harpy.marionette.item.ModItems.SCARLET_STEEL_INGOT;

public enum ModToolMaterials implements ToolMaterial {

    SCARLET_STEEL;

    @Override
    public int getDurability() {
        return 0;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return 9.0f;
    }

    @Override
    public float getAttackDamage() {
        return 3.5f;
    }

    @Override
    public int getMiningLevel() {
        return 3;
    }

    @Override
    public int getEnchantability() {
        return 18;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(SCARLET_STEEL_INGOT);
    }
}