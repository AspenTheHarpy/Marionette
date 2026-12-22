
package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.client.MarionetteClient;
import com.aspen.harpy.marionette.item.ModItems;
import com.aspen.harpy.marionette.item.custom.CurtainCallItem;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    private static final Identifier CURTAIN_CALL_BLOCKING =
            new Identifier("marionette", "item/curtain_call_blocking");

    private static final ModelIdentifier CURTAIN_CALL_INVENTORY =
            new ModelIdentifier("marionette", "curtain_call", "inventory");

    private static final ModelIdentifier PARASOL_INVENTORY =
            new ModelIdentifier("marionette", "parasol", "inventory");

    @Inject(
            method = "getModel",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$getBlockingModel(
            ItemStack stack,
            World world,
            LivingEntity entity,
            int seed,
            CallbackInfoReturnable<BakedModel> cir
    ) {
        if (!stack.isOf(ModItems.CURTAIN_CALL)
                || entity == null
                || !CurtainCallItem.isBlocking(entity)
                || entity.getActiveItem() != stack) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        BakedModel model = client.getBakedModelManager()
                .getModel(CURTAIN_CALL_BLOCKING);

        if (model != null
                && model != client.getBakedModelManager().getMissingModel()) {
            cir.setReturnValue(model);
        }
    }

    @ModifyVariable(
            method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private BakedModel marionette$modifyModel(
            BakedModel original,
            ItemStack stack,
            ModelTransformationMode mode
    ) {
        boolean held = switch (mode) {
            case FIRST_PERSON_RIGHT_HAND,
                 FIRST_PERSON_LEFT_HAND,
                 THIRD_PERSON_RIGHT_HAND,
                 THIRD_PERSON_LEFT_HAND -> true;

            default -> false;
        };

        MinecraftClient client = MinecraftClient.getInstance();

        Identifier modelId;

        if (stack.isOf(ModItems.NEEDLEPOINT)) {

            if (!held && mode != ModelTransformationMode.FIXED) {
                return original;
            }

            modelId = MarionetteClient.NEEDLEPOINT_IN_HAND;

        } else if (stack.isOf(ModItems.THREADWEAVER)) {

            if (!held && mode != ModelTransformationMode.FIXED) {
                return original;
            }

            modelId = MarionetteClient.THREADWEAVER_IN_HAND;

        } else if (stack.isOf(ModItems.CURTAIN_CALL)) {

            if (mode == ModelTransformationMode.FIXED) {

                modelId = MarionetteClient.CURTAIN_CALL_IN_HAND;

            } else if (!held) {

                modelId = CURTAIN_CALL_INVENTORY;

            } else {

                BakedModel blockingModel =
                        client.getBakedModelManager()
                                .getModel(CURTAIN_CALL_BLOCKING);

                if (original == blockingModel
                        && blockingModel != client
                        .getBakedModelManager()
                        .getMissingModel()) {
                    return original;
                }

                modelId = MarionetteClient.CURTAIN_CALL_IN_HAND;
            }

        } else if (stack.isOf(ModItems.PUPPETEERS_CROSS)) {

            if (!held) {
                return original;
            }

            modelId = MarionetteClient.PUPPETEERS_CROSS_IN_HAND;

        } else if (stack.isOf(ModItems.PUPPETEERS_STAFF)) {

            if (!held) {
                return original;
            }

            modelId = MarionetteClient.PUPPETEERS_STAFF_IN_HAND;

        } else if (stack.isOf(ModItems.PARASOL)) {

            if (!held && mode != ModelTransformationMode.FIXED) {
                return PARASOL_INVENTORY.equals(original) ? original :
                        client.getBakedModelManager().getModel(PARASOL_INVENTORY);
            }

            modelId = MarionetteClient.PARASOL_IN_HAND;

        } else {
            return original;
        }

        BakedModel customModel =
                client.getBakedModelManager().getModel(modelId);

        if (customModel == null
                || customModel == client.getBakedModelManager()
                .getMissingModel()) {
            return original;
        }

        return customModel;
    }
}
