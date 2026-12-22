
package com.aspen.harpy.marionette.entity;

import com.aspen.harpy.marionette.ability.TheUnderstudy;
import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;
import com.aspen.harpy.marionette.entity.custom.ThreadEntity;
import com.aspen.harpy.marionette.entity.custom.UnderstudyEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<ThreadEntity> THREAD =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    new Identifier("marionette", "thread"),
                    FabricEntityTypeBuilder.<ThreadEntity>create(
                                    SpawnGroup.MISC,
                                    ThreadEntity::new
                            )
                            .dimensions(
                                    EntityDimensions.fixed(0.1F, 0.1F)
                            )
                            .trackRangeBlocks(64)
                            .trackedUpdateRate(2)
                            .build()
            );

    public static final EntityType<UnderstudyEntity> UNDERSTUDY =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    new Identifier("marionette", "understudy"),
                    FabricEntityTypeBuilder.<UnderstudyEntity>create(
                                    SpawnGroup.MISC,
                                    UnderstudyEntity::new
                            )
                            .dimensions(
                                    EntityDimensions.fixed(0.6F, 1.8F)
                            )
                            .trackRangeBlocks(64)
                            .trackedUpdateRate(1)
                            .disableSaving()
                            .build()
            );

    public static final EntityType<MarionetteEntity> MARIONETTE =
            Registry.register(
                    Registries.ENTITY_TYPE,
                    new Identifier("marionette", "marionette"),
                    FabricEntityTypeBuilder.<MarionetteEntity>create(
                                    SpawnGroup.CREATURE,
                                    MarionetteEntity::new
                            )
                            .dimensions(
                                    EntityDimensions.fixed(0.5F, 1.0F)
                            )
                            .trackRangeBlocks(64)
                            .trackedUpdateRate(2)
                            .build()
            );

    public static void registerEntities() {
        TheUnderstudy.register();

        FabricDefaultAttributeRegistry.register(
                MARIONETTE,
                MarionetteEntity.createMarionetteAttributes()
        );
    }
}
