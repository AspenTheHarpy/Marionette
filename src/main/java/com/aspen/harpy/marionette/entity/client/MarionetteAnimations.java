
package com.aspen.harpy.marionette.entity.client;

import com.aspen.harpy.marionette.entity.custom.MarionetteEntity;

public class MarionetteAnimations {
    private static final float DEG = (float) (Math.PI / 180.0);

    private static final float[] HEAD_TIMES = {
            0.0F, 0.125F, 0.16667F, 0.20833F, 0.25F,
            0.33333F, 0.375F, 0.41667F, 0.45833F, 0.5F
    };

    private static final float[] HEAD_ROLL = {
            2.5F, 2.5F, 12.5F, -10.0F, 2.5F,
            2.5F, 12.5F, -10.0F, 2.5F, 2.5F
    };

    private static final float[] WALK_TIMES = {
            0.0F, 0.25F, 0.5F, 0.75F, 1.0F
    };

    private static final float[] WALK_LEFT_LEG = {
            25.0F, 0.0F, -25.0F, 0.0F, 25.0F
    };

    private static final float[] WALK_RIGHT_LEG = {
            -25.0F, 0.0F, 25.0F, 0.0F, -25.0F
    };

    private static final float[] WALK_LEFT_ARM = {
            -14.0F, 10.0F, 34.0F, 10.0F, -14.0F
    };

    private static final float[] WALK_RIGHT_ARM = {
            34.0F, 10.0F, -14.0F, 10.0F, 34.0F
    };

    private static final float[] CHASE_TIMES = {
            0.0F, 0.125F, 0.25F, 0.375F, 0.5F
    };

    private static final float[] CHASE_LEFT_LEG = {
            36.0F, 0.0F, -36.0F, 0.0F, 36.0F
    };

    private static final float[] CHASE_RIGHT_LEG = {
            -36.0F, 0.0F, 36.0F, 0.0F, -36.0F
    };

    private static final float[] CHASE_LEFT_ARM = {
            62.0F, 76.0F, 90.0F, 76.0F, 62.0F
    };

    private static final float[] CHASE_RIGHT_ARM = {
            90.0F, 76.0F, 62.0F, 76.0F, 90.0F
    };

    private static final float[] ATTACK_TIMES = {
            0.0F, 0.08333F, 0.20833F, 0.29167F, 0.5F
    };

    private static final float[] ATTACK_TORSO = {
            -7.0F, 12.0F, -30.0F, -22.0F, -7.0F
    };

    private static final float[] ATTACK_LEFT_ARM = {
            12.0F, -35.0F, 105.0F, 85.0F, 12.0F
    };

    private static final float[] ATTACK_RIGHT_ARM = {
            12.0F, -45.0F, 115.0F, 90.0F, 12.0F
    };

    private static final float[] ATTACK_LEFT_LEG = {
            0.0F, -10.0F, 22.0F, 12.0F, 0.0F
    };

    private static final float[] ATTACK_RIGHT_LEG = {
            0.0F, 10.0F, -18.0F, -8.0F, 0.0F
    };

    public static void animate(
            MarionetteEntityModel model,
            MarionetteEntity entity,
            float limbAngle,
            float limbDistance,
            float animationProgress
    ) {
        float time = animationProgress / 20.0F;

        boolean moving = limbDistance > 0.05F;
        boolean chasing = entity.getTarget() != null;

        if (moving && chasing) {
            animateChase(model, time);
        } else if (moving) {
            animateWalk(model, time);
        } else {
            animateIdle(model, time);
        }
    }

    private static void animateIdle(MarionetteEntityModel model, float time) {
        float t = loop(time, 2.0F);

        float[] torsoTimes = {0.0F, 0.5F, 1.0F, 1.5F, 2.0F};
        float[] torsoPitch = {-7.0F, -9.0F, -7.0F, -5.0F, -7.0F};
        float[] torsoRoll = {-2.0F, 1.0F, 2.0F, -1.0F, -2.0F};

        float[] leftArmTimes = {0.0F, 0.5F, 1.0F, 1.5F, 2.0F};
        float[] leftArmPitch = {
                11.9889F, 17.0F, 11.9889F, 15.0F, 11.9889F
        };
        float[] leftArmRoll = {
                -7.4454F, 8.0F, -7.4454F, 3.0F, -7.4454F
        };

        float[] rightArmPitch = {
                11.4597F, 17.0F, 11.4597F, 15.0F, 11.4597F
        };
        float[] rightArmYaw = {
                -3.5845F, 0.0F, -3.5845F, 0.0F, -3.5845F
        };
        float[] rightArmRoll = {
                12.1401F, -8.0F, 12.1401F, -3.0F, 12.1401F
        };

        model.torso.pitch = radians(sample(t, torsoTimes, torsoPitch));
        model.torso.roll = radians(sample(t, torsoTimes, torsoRoll));

        model.leftArm.pitch = radians(sample(t, leftArmTimes, leftArmPitch));
        model.leftArm.roll = radians(sample(t, leftArmTimes, leftArmRoll));

        model.rightArm.pitch = radians(sample(t, leftArmTimes, rightArmPitch));
        model.rightArm.yaw = radians(sample(t, leftArmTimes, rightArmYaw));
        model.rightArm.roll = radians(sample(t, leftArmTimes, rightArmRoll));

        animateHead(model, t);
    }

    private static void animateWalk(MarionetteEntityModel model, float time) {
        float t = loop(time, 1.0F);

        model.leftLeg.pitch = radians(sample(t, WALK_TIMES, WALK_LEFT_LEG));
        model.rightLeg.pitch = radians(sample(t, WALK_TIMES, WALK_RIGHT_LEG));

        model.leftArm.pitch = radians(sample(t, WALK_TIMES, WALK_LEFT_ARM));
        model.rightArm.pitch = radians(sample(t, WALK_TIMES, WALK_RIGHT_ARM));

        model.leftArm.roll = radians(4.0F);
        model.rightArm.roll = radians(-4.0F);

        model.torso.pitch = radians(-6.0F);
        model.torso.yaw = radians(sample(
                t,
                WALK_TIMES,
                new float[]{3.0F, 0.0F, -3.0F, 0.0F, 3.0F}
        ));
        model.torso.roll = radians(sample(
                t,
                WALK_TIMES,
                new float[]{0.0F, 3.0F, 0.0F, -3.0F, 0.0F}
        ));

        model.torso.pivotY = 17.0F - sample(
                t,
                WALK_TIMES,
                new float[]{0.0F, 0.35F, 0.0F, 0.35F, 0.0F}
        );

        animateHead(model, t);
    }

    private static void animateChase(MarionetteEntityModel model, float time) {
        float t = loop(time, 0.5F);

        model.leftLeg.pitch = radians(sample(t, CHASE_TIMES, CHASE_LEFT_LEG));
        model.rightLeg.pitch = radians(sample(t, CHASE_TIMES, CHASE_RIGHT_LEG));

        model.leftArm.pitch = radians(sample(t, CHASE_TIMES, CHASE_LEFT_ARM));
        model.rightArm.pitch = radians(sample(t, CHASE_TIMES, CHASE_RIGHT_ARM));

        model.leftArm.roll = radians(8.0F);
        model.rightArm.roll = radians(-8.0F);

        model.torso.pitch = radians(-19.0F);
        model.torso.yaw = radians(sample(
                t,
                CHASE_TIMES,
                new float[]{3.0F, 0.0F, -3.0F, 0.0F, 3.0F}
        ));
        model.torso.roll = radians(sample(
                t,
                CHASE_TIMES,
                new float[]{0.0F, 3.0F, 0.0F, -3.0F, 0.0F}
        ));

        model.torso.pivotY = 17.0F - sample(
                t,
                CHASE_TIMES,
                new float[]{0.0F, 0.35F, 0.0F, 0.35F, 0.0F}
        );

        animateHead(model, t);
    }

    private static void animateAttack(MarionetteEntityModel model, float time) {
        float t = loop(time, 0.5F);

        model.torso.pitch = radians(sample(t, ATTACK_TIMES, ATTACK_TORSO));
        model.torso.yaw = radians(sample(
                t,
                ATTACK_TIMES,
                new float[]{0.0F, -8.0F, 5.0F, 0.0F, 0.0F}
        ));

        model.torso.pivotY = 17.0F - sample(
                t,
                ATTACK_TIMES,
                new float[]{0.0F, -0.35F, 0.35F, 0.0F, 0.0F}
        );

        model.leftArm.pitch = radians(sample(t, ATTACK_TIMES, ATTACK_LEFT_ARM));
        model.rightArm.pitch = radians(sample(t, ATTACK_TIMES, ATTACK_RIGHT_ARM));

        model.leftArm.roll = radians(sample(
                t,
                ATTACK_TIMES,
                new float[]{5.0F, 18.0F, 4.0F, 8.0F, 5.0F}
        ));

        model.rightArm.roll = radians(sample(
                t,
                ATTACK_TIMES,
                new float[]{-5.0F, -18.0F, -4.0F, -8.0F, -5.0F}
        ));

        model.leftArm.yaw = radians(sample(
                t,
                ATTACK_TIMES,
                new float[]{0.0F, 0.0F, -8.0F, 0.0F, 0.0F}
        ));

        model.rightArm.yaw = radians(sample(
                t,
                ATTACK_TIMES,
                new float[]{0.0F, 0.0F, 8.0F, 0.0F, 0.0F}
        ));

        model.leftLeg.pitch = radians(sample(t, ATTACK_TIMES, ATTACK_LEFT_LEG));
        model.rightLeg.pitch = radians(sample(t, ATTACK_TIMES, ATTACK_RIGHT_LEG));

        animateHead(model, t);
    }

    private static void animateHead(MarionetteEntityModel model, float time) {
        float t = loop(time, 0.5F);
        model.head.roll = radians(sample(t, HEAD_TIMES, HEAD_ROLL));
    }

    private static float loop(float time, float duration) {
        return time - (float) Math.floor(time / duration) * duration;
    }

    private static float sample(float time, float[] times, float[] values) {
        if (time <= times[0]) {
            return values[0];
        }

        for (int i = 0; i < times.length - 1; i++) {
            if (time <= times[i + 1]) {
                float progress = (time - times[i]) / (times[i + 1] - times[i]);
                return values[i] + (values[i + 1] - values[i]) * progress;
            }
        }

        return values[values.length - 1];
    }

    private static float radians(float degrees) {
        return degrees * DEG;
    }
}
