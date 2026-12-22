
package com.aspen.harpy.marionette.entity.client;

import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class MarionetteEntityRenderer extends MobEntityRenderer<
        MarionetteEntity,
        MarionetteEntityModel
        > {

    private static final Identifier TEXTURE =
            new Identifier("marionette", "textures/entity/marionette.png");

    public MarionetteEntityRenderer(EntityRendererFactory.Context context) {
        super(
                context,
                new MarionetteEntityModel(
                        context.getPart(MarionetteEntityModel.LAYER)
                ),
                0.3F
        );
    }

    @Override
    public Identifier getTexture(MarionetteEntity entity) {
        return TEXTURE;
    }
}
