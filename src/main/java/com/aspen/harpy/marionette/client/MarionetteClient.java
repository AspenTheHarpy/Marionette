
package com.aspen.harpy.marionette.client;

import com.aspen.harpy.marionette.entity.ModEntities;
import com.aspen.harpy.marionette.item.ModItems;

import com.aspen.harpy.marionette.client.render.ThreadRenderer;
import com.aspen.harpy.marionette.client.render.PorcelainMaskRenderer;
import com.aspen.harpy.marionette.client.render.PuppeteersCloakRenderer;
import com.aspen.harpy.marionette.client.render.UnderstudyRenderer;

import com.aspen.harpy.marionette.entity.client.MarionetteEntityRenderer;
import com.aspen.harpy.marionette.entity.client.MarionetteEntityModel;

import dev.emi.trinkets.api.client.TrinketRendererRegistry;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;

import net.minecraft.util.Identifier;

public class MarionetteClient implements ClientModInitializer {

    public static final Identifier NEEDLEPOINT_IN_HAND =
            new Identifier("marionette", "item/needlepoint_in_hand");

    public static final Identifier THREADWEAVER_IN_HAND =
            new Identifier("marionette", "item/threadweaver_in_hand");

    public static final Identifier PUPPETEERS_CROSS_IN_HAND =
            new Identifier("marionette", "item/puppeteers_cross_in_hand");

    public static final Identifier CURTAIN_CALL_IN_HAND =
            new Identifier("marionette", "item/curtain_call_in_hand");

    public static final Identifier CURTAIN_CALL_BLOCKING =
            new Identifier("marionette", "item/curtain_call_blocking");

    public static final Identifier PUPPETEERS_STAFF_IN_HAND =
            new Identifier("marionette", "item/puppeteers_staff_in_hand");

    public static final Identifier PARASOL_IN_HAND =
            new Identifier("marionette", "item/parasol_in_hand");

    @Override
    public void onInitializeClient() {

        ModelLoadingPlugin.register(context -> {
            context.addModels(
                    NEEDLEPOINT_IN_HAND,
                    THREADWEAVER_IN_HAND,
                    PUPPETEERS_CROSS_IN_HAND,
                    CURTAIN_CALL_IN_HAND,
                    CURTAIN_CALL_BLOCKING,
                    PUPPETEERS_STAFF_IN_HAND,
                    PARASOL_IN_HAND
            );
        });

        EntityRendererRegistry.register(
                ModEntities.THREAD,
                ThreadRenderer::new
        );

        EntityRendererRegistry.register(
                ModEntities.UNDERSTUDY,
                UnderstudyRenderer::new
        );

        EntityModelLayerRegistry.registerModelLayer(
                MarionetteEntityModel.LAYER,
                MarionetteEntityModel::getTexturedModelData
        );

        EntityRendererRegistry.register(
                ModEntities.MARIONETTE,
                MarionetteEntityRenderer::new
        );

        registerMaskRenderers();
        registerCloakRenderer();

        PossessionClient.register();
        StringsAttachedClient.register();

        PlayerAnimations.register();
        AnimationClient.register();
        PossessionBodyRenderer.register();

        MaskAbilityClient.register();

        HudRenderCallback.EVENT.register(
                (context, tickDelta) -> {

                    if (PossessionClient.isPossessing()) {
                        PossessionHud.render(context);
                    } else {
                        PossessionHud.reset();
                    }
                }
        );

        System.out.println("Marionette Models Registered");
        System.out.println("Marionette Thread Renderer Registered");
        System.out.println("Marionette Understudy Renderer Registered");
        System.out.println("Marionette Entity Renderer Registered");
        System.out.println("Marionette Possession Client Registered");
        System.out.println("Marionette Mask Renderers Registered");
        System.out.println("Marionette Cloak Renderer Registered");
        System.out.println("Marionette Strings Attached Sound Registered");
        System.out.println("Marionette Parasol Model Registered");
    }

    private void registerMaskRenderers() {

        PorcelainMaskRenderer renderer =
                new PorcelainMaskRenderer();

        TrinketRendererRegistry.registerRenderer(
                ModItems.BLANK_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.SPLIT_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.COMEDY_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.GASTER_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.HORROR_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.SILENCE_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.FOLLY_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.MARIONETTE_MASK, renderer);

        TrinketRendererRegistry.registerRenderer(
                ModItems.WEIRDER_MASK, renderer);
    }

    private void registerCloakRenderer() {

        TrinketRendererRegistry.registerRenderer(
                ModItems.PUPPETEERS_CLOAK,
                new PuppeteersCloakRenderer()
        );
    }
}
