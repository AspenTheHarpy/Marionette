package com.aspen.harpy.marionette.client.model;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class PorcelainMaskModel {

    private static final float MASK_SCALE = 0.60F;
    private static final float UNIT = 1.0F / 16.0F;
    private static final float TEXTURE_SIZE = 32.0F;

    public void render(
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay
    ) {
        renderStrap(matrices, vertices, light, overlay);
        renderMask(matrices, vertices, light, overlay);
    }

    private void renderMask(
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay
    ) {
        float left = -7.0F * MASK_SCALE;
        float right = 7.0F * MASK_SCALE;

        float top = -4.0F - 8.0F * MASK_SCALE;
        float bottom = -4.0F + 8.0F * MASK_SCALE;

        float depth = -4.75F;

        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {right, top, depth},
                        {left, top, depth},
                        {left, bottom, depth},
                        {right, bottom, depth}
                },
                0, 15, 14, 31,
                0, 0, -1
        );
    }

    private void renderStrap(
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay
    ) {
        float x1 = -4.51F;
        float x2 = 4.51F;

        float y1 = -8.51F;
        float y2 = 0.51F;

        float z1 = -4.41F;
        float z2 = 4.61F;

        // North
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x2, y1, z1},
                        {x1, y1, z1},
                        {x1, y2, z1},
                        {x2, y2, z1}
                },
                8, 8, 16, 16,
                0, 0, -1
        );

        // East
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x2, y1, z2},
                        {x2, y1, z1},
                        {x2, y2, z1},
                        {x2, y2, z2}
                },
                0, 8, 8, 16,
                1, 0, 0
        );

        // South
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x1, y1, z2},
                        {x2, y1, z2},
                        {x2, y2, z2},
                        {x1, y2, z2}
                },
                24, 8, 32, 16,
                0, 0, 1
        );

        // West
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x1, y1, z1},
                        {x1, y1, z2},
                        {x1, y2, z2},
                        {x1, y2, z1}
                },
                16, 8, 24, 16,
                -1, 0, 0
        );

        // Top
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x1, y1, z2},
                        {x2, y1, z2},
                        {x2, y1, z1},
                        {x1, y1, z1}
                },
                16, 8, 8, 0,
                0, -1, 0
        );

        // Bottom
        quad(
                matrices, vertices, light, overlay,
                new float[][]{
                        {x1, y2, z1},
                        {x2, y2, z1},
                        {x2, y2, z2},
                        {x1, y2, z2}
                },
                24, 0, 16, 8,
                0, 1, 0
        );
    }

    private void quad(
            MatrixStack matrices,
            VertexConsumer vertices,
            int light,
            int overlay,
            float[][] points,
            float u1,
            float v1,
            float u2,
            float v2,
            float nx,
            float ny,
            float nz
    ) {
        MatrixStack.Entry entry = matrices.peek();

        Matrix4f position = entry.getPositionMatrix();
        Matrix3f normal = entry.getNormalMatrix();

        float[][] uv = {
                {u1, v1},
                {u2, v1},
                {u2, v2},
                {u1, v2}
        };

        for (int i = 0; i < 4; i++) {
            vertices.vertex(
                            position,
                            points[i][0] * UNIT,
                            points[i][1] * UNIT,
                            points[i][2] * UNIT
                    )
                    .color(255, 255, 255, 255)
                    .texture(
                            uv[i][0] / TEXTURE_SIZE,
                            uv[i][1] / TEXTURE_SIZE
                    )
                    .overlay(overlay)
                    .light(light)
                    .normal(normal, nx, ny, nz)
                    .next();
        }
    }
}