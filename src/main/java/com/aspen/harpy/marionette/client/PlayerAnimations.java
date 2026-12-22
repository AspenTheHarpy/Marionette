package com.aspen.harpy.marionette.client;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;

public class PlayerAnimations {

    public static final Identifier ANIMATION_LAYER =
            new Identifier("marionette", "combat_animation");

    public static final Identifier THE_FINAL_CUT =
            new Identifier("marionette", "the_final_cut");

    public static void register() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                ANIMATION_LAYER,
                1000,
                player -> new ModifierLayer<>()
        );
    }

    @SuppressWarnings("unchecked")
    public static void playFinalCut(AbstractClientPlayerEntity player) {

        var animation = PlayerAnimationRegistry.getAnimation(THE_FINAL_CUT);

        if (animation == null) {
            System.err.println("[Marionette] The Final Cut animation not found!");
            return;
        }

        var layer = (ModifierLayer<IAnimation>)
                PlayerAnimationAccess.getPlayerAssociatedData(player)
                        .get(ANIMATION_LAYER);

        if (layer != null) {
            layer.setAnimation(new KeyframeAnimationPlayer(animation));
        }
    }
}