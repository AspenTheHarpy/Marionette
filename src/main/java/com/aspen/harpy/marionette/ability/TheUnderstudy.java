package com.aspen.harpy.marionette.ability;

import com.aspen.harpy.marionette.entity.ModEntities;
import com.aspen.harpy.marionette.entity.custom.UnderstudyEntity;
import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TheUnderstudy {

    public static final int COOLDOWN = 900;

    private static final int INVISIBILITY_DURATION = 60;

    private static final Map<UUID, Integer> INVISIBLE_PLAYERS =
            new HashMap<>();

    private static final DustParticleEffect SCARLET =
            new DustParticleEffect(
                    new Vector3f(
                            0.85F,
                            0.025F,
                            0.08F
                    ),
                    1.2F
            );

    private TheUnderstudy() {
    }

    public static void register() {

        AttackEntityCallback.EVENT.register(
                (player, world, hand, entity, hitResult) -> {

                    if (!world.isClient
                            && player instanceof ServerPlayerEntity serverPlayer) {

                        breakInvisibility(serverPlayer);
                    }

                    return ActionResult.PASS;
                }
        );
    }

    public static boolean activate(
            ServerPlayerEntity player
    ) {
        if (!player.isAlive()
                || player.isSpectator()
                || Possession.isPossessing(player)
                || !PorcelainMaskAbilities.hasWeirder(player)) {
            return false;
        }

        if (player.hasStatusEffect(StatusEffects.INVISIBILITY)) {
            return false;
        }

        ServerWorld world = player.getServerWorld();

        UnderstudyEntity illusion =
                ModEntities.UNDERSTUDY.create(world);

        if (illusion == null) {
            return false;
        }

        illusion.initialize(player);

        if (!world.spawnEntity(illusion)) {
            return false;
        }

        player.addStatusEffect(
                new StatusEffectInstance(
                        StatusEffects.INVISIBILITY,
                        INVISIBILITY_DURATION,
                        0,
                        false,
                        false,
                        false
                )
        );

        INVISIBLE_PLAYERS.put(
                player.getUuid(),
                INVISIBILITY_DURATION
        );

        playEffects(player);

        return true;
    }

    public static boolean isConcealed(
            ServerPlayerEntity player
    ) {
        return INVISIBLE_PLAYERS.containsKey(
                player.getUuid()
        );
    }

    public static void tick(
            ServerPlayerEntity player
    ) {
        UUID uuid = player.getUuid();

        Integer remaining =
                INVISIBLE_PLAYERS.get(uuid);

        if (remaining == null) {
            return;
        }

        if (!player.isAlive()
                || player.isSpectator()
                || Possession.isPossessing(player)
                || !PorcelainMaskAbilities.hasWeirder(player)
                || !player.hasStatusEffect(StatusEffects.INVISIBILITY)) {

            breakInvisibility(player);
            return;
        }

        remaining--;

        if (remaining <= 0) {

            breakInvisibility(player);

        } else {

            INVISIBLE_PLAYERS.put(
                    uuid,
                    remaining
            );
        }
    }

    public static void breakInvisibility(
            ServerPlayerEntity player
    ) {
        if (INVISIBLE_PLAYERS.remove(
                player.getUuid()
        ) == null) {
            return;
        }

        player.removeStatusEffect(
                StatusEffects.INVISIBILITY
        );
    }

    public static void clear(
            ServerPlayerEntity player
    ) {
        breakInvisibility(player);
    }

    private static void playEffects(
            ServerPlayerEntity player
    ) {
        ServerWorld world = player.getServerWorld();

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.BLOCK_DECORATED_POT_BREAK,
                SoundCategory.PLAYERS,
                0.85F,
                0.85F
        );

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS,
                0.4F,
                1.5F
        );

        world.spawnParticles(
                ParticleTypes.LARGE_SMOKE,
                player.getX(),
                player.getY() + 0.9D,
                player.getZ(),
                24,
                0.35D,
                0.65D,
                0.35D,
                0.035D
        );

        world.spawnParticles(
                SCARLET,
                player.getX(),
                player.getY() + 0.9D,
                player.getZ(),
                36,
                0.45D,
                0.75D,
                0.45D,
                0.0D
        );
    }
}