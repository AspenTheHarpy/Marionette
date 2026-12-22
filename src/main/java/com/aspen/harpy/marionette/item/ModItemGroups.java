package com.aspen.harpy.marionette.item;

import com.aspen.harpy.marionette.Marionette;
import com.aspen.harpy.marionette.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItemGroups {

    public static final ItemGroup COMBAT = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Marionette.MOD_ID, "combat"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemgroup.marionette.combat"))
                    .icon(() -> new ItemStack(ModItems.NEEDLEPOINT))
                    .entries((context, entries) -> {
                        entries.add(ModItems.NEEDLEPOINT);
                        entries.add(ModItems.THREADWEAVER);
                        entries.add(ModItems.CURTAIN_CALL);
                    })
                    .build()
    );

    public static final ItemGroup UTILITY = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Marionette.MOD_ID, "utility"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemgroup.marionette.utility"))
                    .icon(() -> new ItemStack(ModItems.PUPPETEERS_CROSS))
                    .entries((context, entries) -> {
                        entries.add(ModItems.PUPPETEERS_CROSS);
                        entries.add(ModItems.PUPPETEERS_STAFF);
                        entries.add(ModItems.PARASOL);
                    })
                    .build()
    );

    public static final ItemGroup EQUIPMENT = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Marionette.MOD_ID, "equipment"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemgroup.marionette.equipment"))
                    .icon(() -> new ItemStack(ModItems.COMEDY_MASK))
                    .entries((context, entries) -> {
                        entries.add(ModItems.BLANK_MASK);
                        entries.add(ModItems.SPLIT_MASK);
                        entries.add(ModItems.COMEDY_MASK);
                        entries.add(ModItems.GASTER_MASK);
                        entries.add(ModItems.HORROR_MASK);
                        entries.add(ModItems.SILENCE_MASK);
                        entries.add(ModItems.FOLLY_MASK);
                        entries.add(ModItems.MARIONETTE_MASK);
                        entries.add(ModItems.WEIRDER_MASK);
                        entries.add(ModItems.PUPPETEERS_CLOAK);
                    })
                    .build()
    );

    public static final ItemGroup MATERIAL = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(Marionette.MOD_ID, "material"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemgroup.marionette.material"))
                    .icon(() -> new ItemStack(ModItems.SCARLET_STEEL_INGOT))
                    .entries((context, entries) -> {
                        entries.add(ModItems.BRASS_INGOT);
                        entries.add(ModBlocks.BRASS_BLOCK);

                        entries.add(ModItems.SCARLET_STEEL_INGOT);
                        entries.add(ModBlocks.SCARLET_STEEL_BLOCK);

                        entries.add(ModItems.SCARLET_THREAD);
                    })
                    .build()
    );

    public static void registerItemGroups() {

    }
}