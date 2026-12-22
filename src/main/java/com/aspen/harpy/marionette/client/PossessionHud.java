package com.aspen.harpy.marionette.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public final class PossessionHud {

    private static final Identifier WIDGETS =
            new Identifier("minecraft", "textures/gui/widgets.png");

    private static final Identifier ICONS =
            new Identifier("minecraft", "textures/gui/icons.png");

    private static int selectedSlot = 0;

    public static void render(DrawContext context) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (!PossessionClient.isPossessing()
                || client.options.hudHidden) {
            return;
        }

        Entity target = PossessionClient.getTarget();

        if (!(target instanceof LivingEntity living)) {
            return;
        }

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();

        int slots = getSlotCount(living);

        if (slots > 0) {

            selectedSlot = MathHelper.clamp(
                    selectedSlot,
                    0,
                    slots - 1
            );

            renderHotbar(
                    context,
                    width,
                    height,
                    slots
            );
        }

        renderHealth(
                context,
                living,
                width,
                height,
                slots
        );
    }

    private static void renderHotbar(
            DrawContext context,
            int width,
            int height,
            int slots
    ) {

        int barWidth = slots * 20 + 2;

        int x = (width - barWidth) / 2;
        int y = height - 22;

        context.drawTexture(
                WIDGETS,
                x,
                y,
                0,
                0,
                1,
                22
        );

        for (int i = 0; i < slots; i++) {

            context.drawTexture(
                    WIDGETS,
                    x + 1 + i * 20,
                    y,
                    1,
                    0,
                    20,
                    22
            );
        }

        context.drawTexture(
                WIDGETS,
                x + barWidth - 1,
                y,
                181,
                0,
                1,
                22
        );

        context.drawTexture(
                WIDGETS,
                x - 1 + selectedSlot * 20,
                y - 1,
                0,
                22,
                24,
                24
        );
    }

    private static void renderHealth(
            DrawContext context,
            LivingEntity target,
            int width,
            int height,
            int slots
    ) {

        int health = MathHelper.ceil(target.getHealth());

        int maxHealth = MathHelper.ceil(
                target.getMaxHealth()
        );

        int hearts = MathHelper.ceil(maxHealth / 2.0F);

        int heartsPerRow = Math.min(hearts, 10);

        int baseY = slots > 0
                ? height - 35
                : height - 14;

        for (int i = 0; i < hearts; i++) {

            int row = i / 10;
            int column = i % 10;

            int heartsInRow = Math.min(
                    heartsPerRow,
                    hearts - row * 10
            );

            int rowWidth = heartsInRow * 8 + 1;

            int x = (width - rowWidth) / 2
                    + column * 8;

            int y = baseY - row * 10;

            context.drawTexture(
                    ICONS,
                    x,
                    y,
                    16,
                    0,
                    9,
                    9
            );

            int remainingHealth = health - i * 2;

            if (remainingHealth >= 2) {

                context.drawTexture(
                        ICONS,
                        x,
                        y,
                        52,
                        0,
                        9,
                        9
                );

            } else if (remainingHealth == 1) {

                context.drawTexture(
                        ICONS,
                        x,
                        y,
                        61,
                        0,
                        9,
                        9
                );
            }
        }
    }

    public static int getSlotCount(Entity target) {

        if (target instanceof FishEntity
                || target instanceof SquidEntity
                || target instanceof DolphinEntity) {
            return 0;
        }

        if (target instanceof AbstractHorseEntity) {
            return 5;
        }

        if (target instanceof IronGolemEntity
                || target instanceof CowEntity
                || target instanceof PigEntity
                || target instanceof SheepEntity) {
            return 3;
        }

        if (target instanceof WolfEntity
                || target instanceof FoxEntity) {
            return 2;
        }

        return 1;
    }

    public static int getSelectedSlot() {
        return selectedSlot;
    }

    public static void setSelectedSlot(int slot) {

        Entity target = PossessionClient.getTarget();

        if (target == null) {
            return;
        }

        int slots = getSlotCount(target);

        if (slots <= 0) {
            selectedSlot = 0;
            return;
        }

        selectedSlot = MathHelper.clamp(
                slot,
                0,
                slots - 1
        );
    }

    public static void reset() {
        selectedSlot = 0;
    }
}