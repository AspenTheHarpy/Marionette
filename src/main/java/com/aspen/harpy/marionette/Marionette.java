
package com.aspen.harpy.marionette;

import com.aspen.harpy.marionette.ability.Possession;
import com.aspen.harpy.marionette.ability.TheFinalCut;
import com.aspen.harpy.marionette.ability.ThreadTheNeedle;
import com.aspen.harpy.marionette.ability.GrandEntranceManager;

import com.aspen.harpy.marionette.block.ModBlocks;
import com.aspen.harpy.marionette.entity.ModEntities;
import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;
import com.aspen.harpy.marionette.item.ModItems;
import com.aspen.harpy.marionette.item.ModItemGroups;
import com.aspen.harpy.marionette.sound.ModSounds;

import com.aspen.harpy.marionette.networking.PossessionNetworking;
import com.aspen.harpy.marionette.networking.PossessionCombatNetworking;
import com.aspen.harpy.marionette.networking.MaskAbilityNetworking;
import com.aspen.harpy.marionette.networking.GrandEntranceNetworking;
import com.aspen.harpy.marionette.networking.StringsAttachedNetworking;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.command.CommandManager;

public class Marionette implements ModInitializer {

    public static final String MOD_ID = "marionette";

    @Override
    public void onInitialize() {

        ModEntities.registerEntities();
        ModItems.registerItems();
        ModBlocks.registerBlocks();
        ModItemGroups.registerItemGroups();
        ModSounds.registerSounds();

        PossessionNetworking.register();
        PossessionCombatNetworking.register();
        MaskAbilityNetworking.register();

        GrandEntranceNetworking.register();
        GrandEntranceManager.register();

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {

                    dispatcher.register(
                            CommandManager.literal("unpossess")
                                    .executes(context -> {

                                        Possession.release(
                                                context.getSource()
                                                        .getPlayerOrThrow()
                                        );

                                        return 1;
                                    })
                    );
                }
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            for (var player :
                    server.getPlayerManager().getPlayerList()) {

                ThreadTheNeedle.tick(player);
                TheFinalCut.tick(player);
                Possession.tick(player);

                // Check whether this player owns any Marionettes.
                var world = player.getServerWorld();

                boolean hasPuppets = !world.getEntitiesByClass(
                        MarionetteEntity.class,
                        player.getBoundingBox().expand(128.0),
                        puppet -> puppet.getOwner() == player
                ).isEmpty();

                // Only sends a packet when the state changes.
                StringsAttachedNetworking.update(
                        player,
                        hasPuppets
                );
            }

            ThreadTheNeedle.tickFrozenTargets();
        });

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> {

                    if (ThreadTheNeedle.isActive(handler.player)) {
                        ThreadTheNeedle.cancelAbility(handler.player);
                    }

                    TheFinalCut.cancel(handler.player);
                    Possession.release(handler.player);

                    StringsAttachedNetworking.remove(handler.player);
                }
        );
    }
}
