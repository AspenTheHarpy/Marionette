package com.aspen.harpy.marionette.client.render;

import com.aspen.harpy.marionette.ability.ThreadTheNeedle;
import com.aspen.harpy.marionette.entity.custom.ThreadEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class ThreadRenderer extends EntityRenderer<ThreadEntity> {

    private static final Identifier WHITE =
            new Identifier(
                    "marionette",
                    "textures/entity/thread.png"
            );

    private static final int FULL_BRIGHT = 15728880;

    public ThreadRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ThreadEntity entity) {
        return WHITE;
    }

    @Override
    public boolean shouldRender(
            ThreadEntity entity,
            Frustum frustum,
            double x,
            double y,
            double z
    ) {

        Vec3d start;
        Vec3d end;

        if (entity.hasStoredEndpoints()) {

            start = entity.getPos().add(entity.getSnapStart());
            end = entity.getPos().add(entity.getSnapEnd());

        } else {

            Entity a = entity.first();
            Entity b = entity.second();

            if (a == null || b == null) {
                return false;
            }

            start = a.getPos().add(0, a.getHeight() * 0.6, 0);
            end = b.getPos().add(0, b.getHeight() * 0.6, 0);
        }

        Box bounds = new Box(start, end).expand(2.0);

        return frustum.isVisible(bounds);
    }

    private Vec3d center(Entity entity, float tickDelta) {

        return entity.getLerpedPos(tickDelta)
                .add(0, entity.getHeight() * 0.6, 0);
    }

    @Override
    public void render(
            ThreadEntity entity,
            float yaw,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider consumers,
            int light
    ) {

        int phase = entity.phase();

        Vec3d start;
        Vec3d end;

        if (entity.hasStoredEndpoints()) {

            start = entity.getSnapStart();
            end = entity.getSnapEnd();

        } else {

            Entity a = entity.first();
            Entity b = entity.second();

            if (a == null || b == null) {
                return;
            }

            Vec3d origin = entity.getLerpedPos(tickDelta);

            start = center(a, tickDelta).subtract(origin);
            end = center(b, tickDelta).subtract(origin);
        }

        Vec3d axis = end.subtract(start);

        if (axis.lengthSquared() < 0.00001) {
            return;
        }

        Vec3d side = axis.crossProduct(
                new Vec3d(0, 1, 0)
        ).normalize();

        if (side.lengthSquared() < 0.01) {

            side = new Vec3d(1, 0, 0);
        }

        Vec3d up = axis.normalize()
                .crossProduct(side)
                .normalize();

        float phaseTime = entity.phaseTime() + tickDelta;

        float progress = phase == 2
                ? 1.0F
                : phase == 1
                  ? Math.min(
                1.0F,
                phaseTime / entity.getTensionDuration()
        )
                  : 0.0F;

        float broken = phase == 2
                ? Math.min(
                1.0F,
                phaseTime / ThreadTheNeedle.BREAK_DURATION
        )
                : 0.0F;

        if (broken >= 1.0F) {
            return;
        }

        double distanceSquared =
                dispatcher.getSquaredDistanceToCamera(entity);

        int segments;

        if (distanceSquared > 32 * 32) {

            segments = 8;

        } else if (distanceSquared > 16 * 16) {

            segments = 12;

        } else {

            segments = 16;
        }

        VertexConsumer vertices = consumers.getBuffer(
                RenderLayer.getEntityTranslucentEmissive(WHITE)
        );

        MatrixStack.Entry matrix = matrices.peek();

        Vec3d sideOuter = side.multiply(0.025);
        Vec3d upOuter = up.multiply(0.025);

        Vec3d sideInner = side.multiply(0.010);
        Vec3d upInner = up.multiply(0.010);

        float animationTime = phase == 2
                ? entity.age - entity.phaseTime()
                : entity.age + tickDelta;

        animationTime += entity.getId() * 0.37F;

        int coreGreen = 75 + (int) (progress * 100);

        Vec3d previous = point(
                start,
                axis,
                side,
                up,
                0.0,
                phase,
                animationTime,
                progress
        );

        for (int i = 0; i < segments; i++) {

            double t1 = (i + 1.0) / segments;

            Vec3d next = point(
                    start,
                    axis,
                    side,
                    up,
                    t1,
                    phase,
                    animationTime,
                    progress
            );

            Vec3d p = previous;
            Vec3d q = next;

            previous = next;

            int alpha = 255;

            if (phase == 2) {

                int fragment = i / 2;

                double seed =
                        fragment * 2.4
                                + entity.getId() * 0.71;

                double delay =
                        (Math.sin(seed) * 0.5 + 0.5)
                                * 0.22;

                double fragmentProgress = Math.max(
                        0.0,
                        Math.min(
                                1.0,
                                (broken - delay) / (1.0 - delay)
                        )
                );

                double midpoint =
                        (fragment * 2.0 + 1.0) / segments;

                Vec3d pivot = start.add(
                        axis.multiply(midpoint)
                );

                Vec3d drift = side.multiply(
                        Math.sin(seed)
                                * fragmentProgress * 0.7
                ).add(
                        0,
                        fragmentProgress
                                * fragmentProgress
                                * (0.6 + Math.abs(Math.cos(seed)) * 0.6),
                        0
                ).add(
                        up.multiply(
                                Math.cos(seed)
                                        * fragmentProgress * 0.25
                        )
                );

                double shrink =
                        1.0 - fragmentProgress * 0.85;

                p = pivot.add(
                        p.subtract(pivot).multiply(shrink)
                ).add(drift);

                q = pivot.add(
                        q.subtract(pivot).multiply(shrink)
                ).add(drift);

                alpha = (int) (
                        255 * (1.0 - fragmentProgress)
                );
            }

            quad(
                    vertices, matrix, p, q,
                    sideOuter,
                    150, 8, 45, alpha
            );

            quad(
                    vertices, matrix, p, q,
                    upOuter,
                    150, 8, 45, alpha
            );

            quad(
                    vertices, matrix, p, q,
                    sideInner,
                    255, coreGreen, 110, alpha
            );

            quad(
                    vertices, matrix, p, q,
                    upInner,
                    255, coreGreen, 110, alpha
            );
        }
    }

    private Vec3d point(
            Vec3d start,
            Vec3d axis,
            Vec3d side,
            Vec3d up,
            double t,
            int phase,
            float animationTime,
            float progress
    ) {

        double envelope = Math.sin(Math.PI * t);

        double wave = phase == 1
                ? 0.025 + 0.045 * progress
                : phase == 2
                  ? 0.0
                  : 0.035;

        double vibration =
                Math.sin(t * 25 - animationTime * 1.4)
                        * wave
                        * envelope;

        double sag = -0.12
                * (phase == 0 ? 1.0 : 1.0 - progress)
                * envelope;

        return start
                .add(axis.multiply(t))
                .add(side.multiply(vibration))
                .add(up.multiply(sag));
    }

    private void quad(
            VertexConsumer vertices,
            MatrixStack.Entry matrix,
            Vec3d p,
            Vec3d q,
            Vec3d width,
            int red,
            int green,
            int blue,
            int alpha
    ) {

        vertex(
                vertices, matrix, p.subtract(width),
                red, green, blue, alpha, 0, 0
        );

        vertex(
                vertices, matrix, p.add(width),
                red, green, blue, alpha, 0, 1
        );

        vertex(
                vertices, matrix, q.add(width),
                red, green, blue, alpha, 1, 1
        );

        vertex(
                vertices, matrix, q.subtract(width),
                red, green, blue, alpha, 1, 0
        );
    }

    private void vertex(
            VertexConsumer vertices,
            MatrixStack.Entry matrix,
            Vec3d position,
            int red,
            int green,
            int blue,
            int alpha,
            float u,
            float v
    ) {

        vertices.vertex(
                        matrix.getPositionMatrix(),
                        (float) position.x,
                        (float) position.y,
                        (float) position.z
                )
                .color(red, green, blue, alpha)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(FULL_BRIGHT)
                .normal(
                        matrix.getNormalMatrix(),
                        0, 1, 0
                )
                .next();
    }
}