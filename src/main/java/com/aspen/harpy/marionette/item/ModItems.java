package com.aspen.harpy.marionette.item;

import com.aspen.harpy.marionette.Marionette;
import com.aspen.harpy.marionette.item.custom.*;
import com.aspen.harpy.marionette.item.custom.PorcelainMaskItem.MaskType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {

    public static final Item NEEDLEPOINT = registerItem(
            "needlepoint",
            new NeedlepointItem(
                    ModToolMaterials.SCARLET_STEEL,
                    3,
                    -2.0F,
                    new Item.Settings()
            )
    );

    public static final Item THREADWEAVER = registerItem(
            "threadweaver",
            new ThreadweaverItem(
                    ModToolMaterials.SCARLET_STEEL,
                    new Item.Settings()
            )
    );

    public static final Item CURTAIN_CALL = registerItem(
            "curtain_call",
            new CurtainCallItem(
                    ModToolMaterials.SCARLET_STEEL,
                    new Item.Settings()
            )
    );

    public static final Item PUPPETEERS_STAFF = registerItem(
            "puppeteers_staff",
            new PuppeteersStaffItem(
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item SCARLET_STEEL_INGOT = registerItem(
            "scarlet_steel_ingot",
            new Item(new Item.Settings())
    );

    public static final Item BRASS_INGOT = registerItem(
            "brass_ingot",
            new Item(new Item.Settings())
    );

    public static final Item SCARLET_THREAD = registerItem(
            "scarlet_thread",
            new Item(new Item.Settings())
    );

    public static final Item PUPPETEERS_CROSS = registerItem(
            "puppeteers_cross",
            new PuppeteersCrossItem(
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item PARASOL = registerItem(
            "parasol",
            new ParasolItem(
                    new Item.Settings().maxCount(1)
            )
    );

    public static final Item BLANK_MASK =
            registerMask("blank_mask", MaskType.BLANK);

    public static final Item SPLIT_MASK =
            registerMask("split_mask", MaskType.SPLIT);

    public static final Item COMEDY_MASK =
            registerMask("comedy_mask", MaskType.COMEDY);

    public static final Item GASTER_MASK =
            registerMask("gaster_mask", MaskType.GASTER);

    public static final Item HORROR_MASK =
            registerMask("horror_mask", MaskType.HORROR);

    public static final Item SILENCE_MASK =
            registerMask("silence_mask", MaskType.SILENCE);

    public static final Item FOLLY_MASK =
            registerMask("folly_mask", MaskType.FOLLY);

    public static final Item MARIONETTE_MASK =
            registerMask("marionette_mask", MaskType.MARIONETTE);

    public static final Item WEIRDER_MASK =
            registerMask("weirder_mask", MaskType.WEIRDER);

    public static final Item PUPPETEERS_CLOAK = registerItem(
            "puppeteers_cloak",
            new PuppeteersCloakItem(
                    new Item.Settings().maxCount(1)
            )
    );

    private static Item registerItem(String name, Item item) {
        return Registry.register(
                Registries.ITEM,
                new Identifier(Marionette.MOD_ID, name),
                item
        );
    }

    private static Item registerMask(String name, MaskType type) {
        return registerItem(
                name,
                new PorcelainMaskItem(
                        type,
                        new Item.Settings().maxCount(1)
                )
        );
    }

    public static void registerItems() {
    }
}