
package com.aspen.harpy.marionette.item.custom;

import com.aspen.harpy.marionette.sound.ModSounds;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CurtainCallItem extends SwordItem {

    public static final int MAX_ENERGY = 100;
    public static final int DASH_COST = MAX_ENERGY;

    public static final int PASSIVE_REGEN_INTERVAL = 10;
    public static final int PASSIVE_REGEN_AMOUNT = 1;

    public static final float BLOCK_REDUCTION = 0.5F;
    public static final float BLOCK_ENERGY_MULTIPLIER = 10.0F;

    private static final String ENERGY_KEY = "CurtainCallEnergy";

    private final Multimap<EntityAttribute, EntityAttributeModifier> modifiers;

    public CurtainCallItem(ToolMaterial material, Settings settings) {
        super(material, 0, -2.8F, settings);

        ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier>
                builder = ImmutableMultimap.builder();

        builder.put(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(
                        ATTACK_DAMAGE_MODIFIER_ID,
                        "Weapon modifier",
                        8.0D,
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        builder.put(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(
                        ATTACK_SPEED_MODIFIER_ID,
                        "Weapon modifier",
                        -2.8D,
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        this.modifiers = builder.build();
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier>
    getAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND
                ? modifiers
                : super.getAttributeModifiers(slot);
    }

    public static int getEnergy(ItemStack stack) {
        if (!stack.hasNbt()) {
            return 0;
        }

        return MathHelper.clamp(
                stack.getNbt().getInt(ENERGY_KEY),
                0,
                MAX_ENERGY
        );
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.getOrCreateNbt().putInt(
                ENERGY_KEY,
                MathHelper.clamp(energy, 0, MAX_ENERGY)
        );
    }

    public static void addEnergy(ItemStack stack, int amount) {
        setEnergy(stack, getEnergy(stack) + amount);
    }

    public static void addEnergy(
            ItemStack stack,
            int amount,
            LivingEntity entity
    ) {
        if (entity.getWorld().isClient || amount <= 0) {
            return;
        }

        int previousEnergy = getEnergy(stack);

        if (previousEnergy >= MAX_ENERGY) {
            return;
        }

        addEnergy(stack, amount);

        if (previousEnergy < MAX_ENERGY
                && getEnergy(stack) >= MAX_ENERGY) {
            playRechargeSound(entity);
        }
    }

    public static boolean consumeEnergy(ItemStack stack, int amount) {
        if (amount < 0 || getEnergy(stack) < amount) {
            return false;
        }

        setEnergy(stack, getEnergy(stack) - amount);
        return true;
    }

    private static void playRechargeSound(LivingEntity entity) {
        if (!(entity instanceof ServerPlayerEntity player)) {
            return;
        }

        player.networkHandler.sendPacket(
                new PlaySoundS2CPacket(
                        RegistryEntry.of(ModSounds.ABILITY_READY),
                        SoundCategory.PLAYERS,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        1.0F,
                        1.0F,
                        player.getRandom().nextLong()
                )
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
        super.inventoryTick(stack, world, entity, slot, selected);

        if (world.isClient
                || !selected
                || !(entity instanceof PlayerEntity player)) {
            return;
        }

        if (getEnergy(stack) >= MAX_ENERGY) {
            return;
        }

        if (world.getTime() % PASSIVE_REGEN_INTERVAL == 0) {
            addEnergy(stack, PASSIVE_REGEN_AMOUNT, player);
        }
    }

    public static boolean isBlocking(LivingEntity entity) {
        return entity.isUsingItem()
                && entity.getActiveItem().getItem() instanceof CurtainCallItem;
    }

    public static float modifyIncomingDamage(
            LivingEntity entity,
            DamageSource source,
            float amount
    ) {
        if (entity.getWorld().isClient
                || amount <= 0
                || !isBlocking(entity)) {
            return amount;
        }

        // Completely negate fall damage while actively blocking.
        if (source.isIn(DamageTypeTags.IS_FALL)) {
            return 0.0F;
        }

        // These damage types cannot be blocked.
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || source.isIn(DamageTypeTags.BYPASSES_SHIELD)) {
            return amount;
        }

        Vec3d sourcePosition = source.getPosition();

        if (sourcePosition == null) {
            return amount;
        }

        Vec3d facing = entity.getRotationVec(1.0F);

        facing = new Vec3d(
                facing.x,
                0,
                facing.z
        ).normalize();

        Vec3d incoming = sourcePosition.subtract(entity.getPos());

        incoming = new Vec3d(
                incoming.x,
                0,
                incoming.z
        ).normalize();

        // Only block attacks coming from the direction the entity faces.
        if (facing.dotProduct(incoming) <= 0) {
            return amount;
        }

        float blockedDamage = amount * BLOCK_REDUCTION;

        ItemStack stack = entity.getActiveItem();

        int bonusEnergy = Math.max(
                1,
                Math.round(blockedDamage * BLOCK_ENERGY_MULTIPLIER)
        );

        addEnergy(stack, bonusEnergy, entity);

        entity.getWorld().playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                ModSounds.CURTAIN_CALL_BLOCK,
                SoundCategory.PLAYERS,
                1.0F,
                1.0F
        );

        return amount - blockedDamage;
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

        user.setCurrentHand(hand);

        return TypedActionResult.consume(stack);
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BLOCK;
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return 72000;
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return MathHelper.clamp(
                Math.round(13.0F * getEnergy(stack) / MAX_ENERGY),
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
}
