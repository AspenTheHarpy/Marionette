package com.aspen.harpy.marionette.block;

import com.aspen.harpy.marionette.Marionette;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block BRASS_BLOCK = registerBlock(
            "brass_block",
            new Block(AbstractBlock.Settings.copy(Blocks.GOLD_BLOCK))
    );

    public static final Block SCARLET_STEEL_BLOCK = registerBlock(
            "scarlet_steel_block",
            new Block(AbstractBlock.Settings.copy(Blocks.NETHERITE_BLOCK))
    );

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);

        return Registry.register(
                Registries.BLOCK,
                new Identifier(Marionette.MOD_ID, name),
                block
        );
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(
                Registries.ITEM,
                new Identifier(Marionette.MOD_ID, name),
                new BlockItem(block, new Item.Settings())
        );
    }

    public static void registerBlocks() {
        System.out.println("Marionette Blocks Registered");
    }
}