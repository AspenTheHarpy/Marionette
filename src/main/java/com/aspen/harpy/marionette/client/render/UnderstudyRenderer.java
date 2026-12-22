package com.aspen.harpy.marionette.client.render;

import com.aspen.harpy.marionette.entity.custom.UnderstudyEntity;
import com.mojang.authlib.GameProfile;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.UUID;

public class UnderstudyRenderer
        extends EntityRenderer<UnderstudyEntity> {

    public UnderstudyRenderer(
            EntityRendererFactory.Context context
    ) {
        super(context);
        shadowRadius = 0.5F;
    }

    @Override
    public void render(
            UnderstudyEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light
    ) {
        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.world == null) {
            return;
        }

        UUID ownerUuid = entity.getOwnerUuid();

        if (ownerUuid == null) {
            return;
        }

        PlayerEntity owner =
                client.world.getPlayerByUuid(ownerUuid);

        if (!(owner instanceof AbstractClientPlayerEntity player)) {
            return;
        }

        OtherClientPlayerEntity replica =
                new OtherClientPlayerEntity(
                        client.world,
                        new GameProfile(
                                ownerUuid,
                                player.getGameProfile().getName()
                        )
                );

        replica.setPosition(entity.getPos());

        replica.setYaw(yaw);
        replica.prevYaw = yaw;

        replica.setPitch(0.0F);
        replica.prevPitch = 0.0F;

        replica.bodyYaw = yaw;
        replica.prevBodyYaw = yaw;

        replica.headYaw = yaw;
        replica.prevHeadYaw = yaw;

        replica.age = entity.age;

        replica.setInvisible(false);
        replica.setSprinting(true);

        replica.setOnGround(entity.isOnGround());

        replica.setMainArm(player.getMainArm());

        for (EquipmentSlot slot : EquipmentSlot.values()) {

            replica.equipStack(
                    slot,
                    player.getEquippedStack(slot).copy()
            );
        }

        copyTrinkets(player, replica);

        float movement = (float) Math.sqrt(
                MathHelper.square(
                        entity.getX() - entity.prevX
                )
                        + MathHelper.square(
                        entity.getZ() - entity.prevZ
                )
        );

        replica.limbAnimator.setSpeed(
                MathHelper.clamp(
                        movement * 4.0F,
                        0.0F,
                        1.0F
                )
        );

        replica.limbAnimator.updateLimbs(
                MathHelper.clamp(
                        movement * 4.0F,
                        0.0F,
                        1.0F
                ),
                1.0F
        );

        client.getEntityRenderDispatcher().render(
                replica,
                0.0D,
                0.0D,
                0.0D,
                yaw,
                tickDelta,
                matrices,
                vertexConsumers,
                light
        );

        super.render(
                entity,
                yaw,
                tickDelta,
                matrices,
                vertexConsumers,
                light
        );
    }

    private void copyTrinkets(
            AbstractClientPlayerEntity source,
            OtherClientPlayerEntity destination
    ) {
        TrinketsApi.getTrinketComponent(source)
                .ifPresent(sourceComponent -> {

                    TrinketsApi.getTrinketComponent(destination)
                            .ifPresent(destinationComponent -> {

                                sourceComponent.getInventory()
                                        .forEach((group, slots) -> {

                                            var destinationGroup =
                                                    destinationComponent
                                                            .getInventory()
                                                            .get(group);

                                            if (destinationGroup == null) {
                                                return;
                                            }

                                            slots.forEach((slot, inventory) -> {

                                                var destinationInventory =
                                                        destinationGroup.get(slot);

                                                if (destinationInventory == null) {
                                                    return;
                                                }

                                                int size = Math.min(
                                                        inventory.size(),
                                                        destinationInventory.size()
                                                );

                                                for (int i = 0; i < size; i++) {

                                                    ItemStack stack =
                                                            inventory.getStack(i);

                                                    destinationInventory.setStack(
                                                            i,
                                                            stack.copy()
                                                    );
                                                }
                                            });
                                        });
                            });
                });
    }

    @Override
    public Identifier getTexture(
            UnderstudyEntity entity
    ) {
        MinecraftClient client =
                MinecraftClient.getInstance();

        UUID uuid = entity.getOwnerUuid();

        if (client.world != null && uuid != null) {

            PlayerEntity owner =
                    client.world.getPlayerByUuid(uuid);

            if (owner instanceof AbstractClientPlayerEntity player) {
                return player.getSkinTexture();
            }
        }

        return DefaultSkinHelper.getTexture(
                uuid != null
                        ? uuid
                        : entity.getUuid()
        );
    }
}