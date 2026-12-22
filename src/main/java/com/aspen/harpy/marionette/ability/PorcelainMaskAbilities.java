package com.aspen.harpy.marionette.item;

import com.aspen.harpy.marionette.ability.BetweenTheCracks;
import com.aspen.harpy.marionette.ability.Possession;
import com.aspen.harpy.marionette.ability.StageFright;
import com.aspen.harpy.marionette.ability.TheUnderstudy;
import com.aspen.harpy.marionette.item.custom.PorcelainMaskItem.MaskType;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PorcelainMaskAbilities {

    private static final double COMEDY_SPEED_BONUS = 0.20D;
    private static final float COMEDY_JUMP_MULTIPLIER = 1.30F;
    private static final float COMEDY_STEP_HEIGHT = 1.0F;

    private static final double SILENCE_DETECTION_MULTIPLIER = 0.50D;

    private static final float FOLLY_AIR_CONTROL_MULTIPLIER = 1.50F;
    private static final double FOLLY_DASH_SPEED = 1.15D;
    private static final double FOLLY_DASH_LIFT = 0.22D;

    private static final double MARIONETTE_SPEED_MULTIPLIER = 1.25D;

    private static final float SPLIT_WHITE_INCOMING = 0.80F;
    private static final float SPLIT_WHITE_OUTGOING = 0.85F;
    private static final float SPLIT_BLACK_INCOMING = 1.15F;
    private static final float SPLIT_BLACK_OUTGOING = 1.20F;

    public static final int SPLIT_COOLDOWN = 200;
    public static final int GASTER_COOLDOWN = BetweenTheCracks.COOLDOWN;
    public static final int HORROR_COOLDOWN = StageFright.COOLDOWN;
    public static final int WEIRDER_COOLDOWN = TheUnderstudy.COOLDOWN;

    private static final String SPLIT_SIDE_KEY = "SplitBlackSide";
    private static final String COOLDOWN_KEY = "MaskAbilityCooldown";

    private static final Set<UUID> FOLLY_DASH_USED =
            new HashSet<>();

    private static final Map<UUID, Integer> SPLIT_COOLDOWNS =
            new HashMap<>();

    private static final Map<UUID, Integer> GASTER_COOLDOWNS =
            new HashMap<>();

    private static final Map<UUID, Integer> HORROR_COOLDOWNS =
            new HashMap<>();

    private static final Map<UUID, Integer> WEIRDER_COOLDOWNS =
            new HashMap<>();

    private static final DustParticleEffect SCARLET_DUST =
            new DustParticleEffect(
                    new Vector3f(0.85F, 0.025F, 0.08F),
                    1.0F
            );

    private PorcelainMaskAbilities() {
    }

    public static ItemStack getEquippedMask(
            LivingEntity entity,
            Item mask
    ) {
        return TrinketsApi.getTrinketComponent(entity)
                .map(component -> component.getEquipped(mask))
                .filter(entries -> !entries.isEmpty())
                .map(entries -> entries.get(0).getRight())
                .orElse(ItemStack.EMPTY);
    }

    public static boolean isWearing(
            LivingEntity entity,
            Item mask
    ) {
        return TrinketsApi.getTrinketComponent(entity)
                .map(component -> component.isEquipped(mask))
                .orElse(false);
    }

    public static boolean isNameless(LivingEntity entity) {
        return isWearing(entity, ModItems.BLANK_MASK);
    }

    public static boolean hasComedy(LivingEntity entity) {
        return isWearing(entity, ModItems.COMEDY_MASK);
    }

    public static boolean hasSilence(LivingEntity entity) {
        return isWearing(entity, ModItems.SILENCE_MASK);
    }

    public static boolean hasFolly(LivingEntity entity) {
        return isWearing(entity, ModItems.FOLLY_MASK);
    }

    public static boolean hasMarionette(LivingEntity entity) {
        return isWearing(entity, ModItems.MARIONETTE_MASK);
    }

    public static boolean hasSplit(LivingEntity entity) {
        return isWearing(entity, ModItems.SPLIT_MASK);
    }

    public static boolean hasGaster(LivingEntity entity) {
        return isWearing(entity, ModItems.GASTER_MASK);
    }

    public static boolean hasHorror(LivingEntity entity) {
        return isWearing(entity, ModItems.HORROR_MASK);
    }

    public static boolean hasWeirder(LivingEntity entity) {
        return isWearing(entity, ModItems.WEIRDER_MASK);
    }

    public static boolean hasActiveAbility(LivingEntity entity) {
        return hasSplit(entity)
                || hasGaster(entity)
                || hasHorror(entity)
                || hasWeirder(entity);
    }

    public static int getMaximumCooldown(MaskType type) {
        return switch (type) {
            case SPLIT -> SPLIT_COOLDOWN;
            case GASTER -> GASTER_COOLDOWN;
            case HORROR -> HORROR_COOLDOWN;
            case WEIRDER -> WEIRDER_COOLDOWN;
            default -> 0;
        };
    }

    public static void addModifiers(
            MaskType type,
            Multimap<EntityAttribute, EntityAttributeModifier> modifiers,
            UUID uuid
    ) {
        if (type == MaskType.COMEDY) {

            modifiers.put(
                    EntityAttributes.GENERIC_MOVEMENT_SPEED,
                    new EntityAttributeModifier(
                            uuid,
                            "Marionette Comedy movement speed",
                            COMEDY_SPEED_BONUS,
                            EntityAttributeModifier.Operation.MULTIPLY_TOTAL
                    )
            );
        }
    }

    public static float modifyJumpVelocity(
            LivingEntity entity,
            float original
    ) {
        return hasComedy(entity)
                ? original * COMEDY_JUMP_MULTIPLIER
                : original;
    }

    public static float modifyStepHeight(
            LivingEntity entity,
            float original
    ) {
        return hasComedy(entity)
                ? Math.max(original, COMEDY_STEP_HEIGHT)
                : original;
    }

    public static boolean suppressFootsteps(Entity entity) {
        return entity instanceof LivingEntity living
                && hasSilence(living);
    }

    public static boolean suppressVibration(
            Entity entity,
            GameEvent event
    ) {
        return suppressFootsteps(entity)
                && event == GameEvent.STEP;
    }

    public static double modifyDetectionRange(
            LivingEntity target,
            Entity observer,
            double original
    ) {
        if (observer instanceof HostileEntity
                && hasSilence(target)) {

            return original * SILENCE_DETECTION_MULTIPLIER;
        }

        return original;
    }

    public static boolean preventFallDamage(
            LivingEntity entity
    ) {
        return hasFolly(entity);
    }

    public static float modifyAirControl(
            LivingEntity entity,
            float original
    ) {
        if (!hasFolly(entity)
                || entity.isOnGround()
                || entity.isTouchingWater()
                || entity.isInLava()
                || entity.isFallFlying()
                || entity.hasVehicle()) {
            return original;
        }

        return original * FOLLY_AIR_CONTROL_MULTIPLIER;
    }

    public static boolean isFollyAirborne(
            PlayerEntity player
    ) {
        return player.isAlive()
                && !player.isSpectator()
                && !player.isOnGround()
                && !player.isTouchingWater()
                && !player.isInLava()
                && !player.isFallFlying()
                && !player.isClimbing()
                && !player.hasVehicle()
                && !player.getAbilities().flying;
    }

    public static boolean canFollyDash(
            ServerPlayerEntity player
    ) {
        return hasFolly(player)
                && isFollyAirborne(player)
                && !Possession.isPossessing(player)
                && !FOLLY_DASH_USED.contains(player.getUuid());
    }

    public static Vec3d getFollyDashDirection(
            PlayerEntity player,
            float forward,
            float sideways
    ) {
        forward = MathHelper.clamp(
                forward,
                -1.0F,
                1.0F
        );

        sideways = MathHelper.clamp(
                sideways,
                -1.0F,
                1.0F
        );

        Vec3d direction = new Vec3d(
                sideways,
                0.0D,
                forward
        );

        if (direction.lengthSquared() < 0.0001D) {
            direction = new Vec3d(0.0D, 0.0D, 1.0D);
        }

        return direction.normalize().rotateY(
                -player.getYaw()
                        * MathHelper.RADIANS_PER_DEGREE
        );
    }

    public static Vec3d getFollyDashVelocity(
            Vec3d direction
    ) {
        return new Vec3d(
                direction.x * FOLLY_DASH_SPEED,
                FOLLY_DASH_LIFT,
                direction.z * FOLLY_DASH_SPEED
        );
    }

    public static boolean performFollyDash(
            ServerPlayerEntity player,
            float forward,
            float sideways
    ) {
        if (!canFollyDash(player)) {
            return false;
        }

        if (!Float.isFinite(forward)
                || !Float.isFinite(sideways)) {
            return false;
        }

        Vec3d direction = getFollyDashDirection(
                player,
                forward,
                sideways
        );

        FOLLY_DASH_USED.add(player.getUuid());

        player.setVelocity(
                getFollyDashVelocity(direction)
        );

        player.velocityModified = true;
        player.fallDistance = 0.0F;

        playFollyDashEffects(player, direction);

        return true;
    }

    private static void playFollyDashEffects(
            ServerPlayerEntity player,
            Vec3d direction
    ) {
        ServerWorld world = player.getServerWorld();

        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                SoundCategory.PLAYERS,
                0.65F,
                1.45F
        );

        for (int i = 0; i < 12; i++) {

            double distance = i * 0.12D;

            Vec3d position = player.getPos()
                    .add(0.0D, 0.9D, 0.0D)
                    .subtract(direction.multiply(distance));

            world.spawnParticles(
                    SCARLET_DUST,
                    position.x,
                    position.y,
                    position.z,
                    3,
                    0.12D,
                    0.18D,
                    0.12D,
                    0.0D
            );
        }
    }

    public static boolean hasUsedFollyDash(
            ServerPlayerEntity player
    ) {
        return FOLLY_DASH_USED.contains(player.getUuid());
    }

    public static double getPossessionSpeedMultiplier(
            LivingEntity entity
    ) {
        return hasMarionette(entity)
                ? MARIONETTE_SPEED_MULTIPLIER
                : 1.0D;
    }

    public static boolean isBlackSide(ItemStack stack) {
        return stack.hasNbt()
                && stack.getNbt().getBoolean(SPLIT_SIDE_KEY);
    }

    public static void setBlackSide(
            ItemStack stack,
            boolean blackSide
    ) {
        stack.getOrCreateNbt().putBoolean(
                SPLIT_SIDE_KEY,
                blackSide
        );
    }

    public static int getCooldown(ItemStack stack) {

        if (!stack.hasNbt()) {
            return 0;
        }

        return Math.max(
                0,
                stack.getNbt().getInt(COOLDOWN_KEY)
        );
    }

    public static void setCooldown(
            ItemStack stack,
            int cooldown
    ) {
        if (cooldown <= 0) {

            stack.removeSubNbt(COOLDOWN_KEY);

            return;
        }

        stack.getOrCreateNbt().putInt(
                COOLDOWN_KEY,
                cooldown
        );
    }

    public static void activateEquippedAbility(
            ServerPlayerEntity player
    ) {
        if (!player.isAlive()
                || player.isSpectator()
                || Possession.isPossessing(player)) {
            return;
        }

        if (hasSplit(player)) {

            toggleSplit(player);

        } else if (hasGaster(player)) {

            activateGaster(player);

        } else if (hasHorror(player)) {

            activateHorror(player);

        } else if (hasWeirder(player)) {

            activateWeirder(player);
        }
    }

    private static void sendCooldownMessage(
            ServerPlayerEntity player,
            int cooldown
    ) {
        player.sendMessage(
                Text.translatable(
                        "ability.marionette.cooldown",
                        String.format(
                                Locale.ROOT,
                                "%.1f",
                                cooldown / 20.0F
                        )
                ).formatted(Formatting.RED),
                true
        );
    }

    public static boolean toggleSplit(
            ServerPlayerEntity player
    ) {
        ItemStack stack = getEquippedMask(
                player,
                ModItems.SPLIT_MASK
        );

        if (stack.isEmpty()) {
            return false;
        }

        int cooldown = SPLIT_COOLDOWNS.getOrDefault(
                player.getUuid(),
                0
        );

        if (cooldown > 0) {

            sendCooldownMessage(player, cooldown);

            return false;
        }

        boolean blackSide = !isBlackSide(stack);

        setBlackSide(stack, blackSide);

        SPLIT_COOLDOWNS.put(
                player.getUuid(),
                SPLIT_COOLDOWN
        );

        setCooldown(stack, SPLIT_COOLDOWN);

        player.sendMessage(
                Text.translatable(
                        blackSide
                                ? "ability.marionette.split.black"
                                : "ability.marionette.split.white"
                ).formatted(
                        blackSide
                                ? Formatting.DARK_RED
                                : Formatting.WHITE
                ),
                true
        );

        player.getServerWorld().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.BLOCK_DECORATED_POT_HIT,
                SoundCategory.PLAYERS,
                0.8F,
                blackSide ? 0.8F : 1.2F
        );

        return true;
    }

    public static boolean activateGaster(
            ServerPlayerEntity player
    ) {
        ItemStack stack = getEquippedMask(
                player,
                ModItems.GASTER_MASK
        );

        if (stack.isEmpty()) {
            return false;
        }

        int cooldown = GASTER_COOLDOWNS.getOrDefault(
                player.getUuid(),
                0
        );

        if (cooldown > 0) {

            sendCooldownMessage(player, cooldown);

            return false;
        }

        if (!BetweenTheCracks.activate(player)) {

            player.sendMessage(
                    Text.translatable(
                            "ability.marionette.between_the_cracks.blocked"
                    ).formatted(Formatting.RED),
                    true
            );

            return false;
        }

        GASTER_COOLDOWNS.put(
                player.getUuid(),
                GASTER_COOLDOWN
        );

        setCooldown(stack, GASTER_COOLDOWN);

        return true;
    }

    public static boolean activateHorror(
            ServerPlayerEntity player
    ) {
        ItemStack stack = getEquippedMask(
                player,
                ModItems.HORROR_MASK
        );

        if (stack.isEmpty()) {
            return false;
        }

        int cooldown = HORROR_COOLDOWNS.getOrDefault(
                player.getUuid(),
                0
        );

        if (cooldown > 0) {

            sendCooldownMessage(player, cooldown);

            return false;
        }

        if (!StageFright.activate(player)) {
            return false;
        }

        HORROR_COOLDOWNS.put(
                player.getUuid(),
                HORROR_COOLDOWN
        );

        setCooldown(stack, HORROR_COOLDOWN);

        return true;
    }

    public static boolean activateWeirder(
            ServerPlayerEntity player
    ) {
        ItemStack stack = getEquippedMask(
                player,
                ModItems.WEIRDER_MASK
        );

        if (stack.isEmpty()) {
            return false;
        }

        int cooldown = WEIRDER_COOLDOWNS.getOrDefault(
                player.getUuid(),
                0
        );

        if (cooldown > 0) {

            sendCooldownMessage(player, cooldown);

            return false;
        }

        if (!TheUnderstudy.activate(player)) {
            return false;
        }

        WEIRDER_COOLDOWNS.put(
                player.getUuid(),
                WEIRDER_COOLDOWN
        );

        setCooldown(stack, WEIRDER_COOLDOWN);

        return true;
    }

    public static float modifyDamage(
            LivingEntity victim,
            DamageSource source,
            float amount
    ) {
        if (amount > 0.0F
                && source.getAttacker()
                instanceof ServerPlayerEntity player
                && player != victim) {

            TheUnderstudy.breakInvisibility(player);
        }

        if (amount <= 0.0F
                || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return amount;
        }

        if (source.getAttacker() instanceof LivingEntity attacker
                && attacker != victim) {

            ItemStack attackerMask = getEquippedMask(
                    attacker,
                    ModItems.SPLIT_MASK
            );

            if (!attackerMask.isEmpty()) {

                amount *= isBlackSide(attackerMask)
                        ? SPLIT_BLACK_OUTGOING
                        : SPLIT_WHITE_OUTGOING;
            }
        }

        ItemStack victimMask = getEquippedMask(
                victim,
                ModItems.SPLIT_MASK
        );

        if (!victimMask.isEmpty()) {

            amount *= isBlackSide(victimMask)
                    ? SPLIT_BLACK_INCOMING
                    : SPLIT_WHITE_INCOMING;
        }

        return amount;
    }

    public static void tick(ServerPlayerEntity player) {

        if (player.isOnGround() || !player.isAlive()) {

            FOLLY_DASH_USED.remove(player.getUuid());
        }

        tickCooldown(
                player,
                ModItems.SPLIT_MASK,
                SPLIT_COOLDOWNS
        );

        tickCooldown(
                player,
                ModItems.GASTER_MASK,
                GASTER_COOLDOWNS
        );

        tickCooldown(
                player,
                ModItems.HORROR_MASK,
                HORROR_COOLDOWNS
        );

        tickCooldown(
                player,
                ModItems.WEIRDER_MASK,
                WEIRDER_COOLDOWNS
        );

        StageFright.tick(player);
        TheUnderstudy.tick(player);
    }

    private static void tickCooldown(
            ServerPlayerEntity player,
            Item mask,
            Map<UUID, Integer> cooldowns
    ) {
        UUID uuid = player.getUuid();

        int cooldown = cooldowns.getOrDefault(
                uuid,
                0
        );

        if (cooldown > 0) {

            cooldown--;

            if (cooldown == 0) {

                cooldowns.remove(uuid);

            } else {

                cooldowns.put(uuid, cooldown);
            }
        }

        ItemStack stack = getEquippedMask(
                player,
                mask
        );

        if (!stack.isEmpty()
                && getCooldown(stack) != cooldown) {

            setCooldown(stack, cooldown);
        }
    }

    public static void clear(ServerPlayerEntity player) {

        FOLLY_DASH_USED.remove(player.getUuid());

        TheUnderstudy.clear(player);
    }

    public static void appendTooltip(
            MaskType type,
            List<Text> tooltip
    ) {
        switch (type) {

            case BLANK -> addAbilityTooltip(
                    tooltip, "nameless", 2
            );

            case COMEDY -> addAbilityTooltip(
                    tooltip, "last_laugh", 3
            );

            case SILENCE -> addAbilityTooltip(
                    tooltip, "not_a_word", 3
            );

            case FOLLY -> addAbilityTooltip(
                    tooltip, "fools_flight", 3
            );

            case MARIONETTE -> addAbilityTooltip(
                    tooltip, "master_of_strings", 1
            );

            case SPLIT -> addAbilityTooltip(
                    tooltip, "two_sides", 3
            );

            case GASTER -> addAbilityTooltip(
                    tooltip, "between_the_cracks", 3
            );

            case HORROR -> addAbilityTooltip(
                    tooltip, "stage_fright", 4
            );

            case WEIRDER -> addAbilityTooltip(
                    tooltip, "the_understudy", 4
            );
        }
    }

    public static void appendSplitTooltip(
            ItemStack stack,
            List<Text> tooltip
    ) {
        boolean blackSide = isBlackSide(stack);

        tooltip.add(Text.empty());

        tooltip.add(
                Text.translatable(
                        blackSide
                                ? "ability.marionette.split.black"
                                : "ability.marionette.split.white"
                ).formatted(
                        blackSide
                                ? Formatting.DARK_RED
                                : Formatting.WHITE
                )
        );

        tooltip.add(
                Text.translatable(
                        blackSide
                                ? "ability.marionette.split.black.damage"
                                : "ability.marionette.split.white.damage"
                ).formatted(Formatting.GRAY)
        );

        tooltip.add(
                Text.translatable(
                        blackSide
                                ? "ability.marionette.split.black.defense"
                                : "ability.marionette.split.white.defense"
                ).formatted(Formatting.GRAY)
        );
    }

    private static void addAbilityTooltip(
            List<Text> tooltip,
            String ability,
            int descriptionLines
    ) {
        String key = "ability.marionette." + ability;

        tooltip.add(Text.empty());

        tooltip.add(
                Text.translatable(key)
                        .formatted(Formatting.DARK_RED)
        );

        for (int i = 1; i <= descriptionLines; i++) {

            String suffix = i == 1
                    ? ".description"
                    : ".description" + i;

            tooltip.add(
                    Text.translatable(key + suffix)
                            .formatted(Formatting.GRAY)
            );
        }
    }
}