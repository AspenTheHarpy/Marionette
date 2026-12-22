package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.PorcelainMaskAbilities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public abstract class DamageSourceMixin {

    @Shadow
    public abstract Entity getAttacker();

    @Inject(
            method = "getDeathMessage",
            at = @At("RETURN"),
            cancellable = true
    )
    private void marionette$hideKillerIdentity(
            LivingEntity victim,
            CallbackInfoReturnable<Text> cir
    ) {
        if (!(victim instanceof PlayerEntity)) {
            return;
        }

        Entity attacker = getAttacker();

        if (!(attacker instanceof PlayerEntity player)) {
            return;
        }

        if (!PorcelainMaskAbilities.isNameless(player)) {
            return;
        }

        Text original = cir.getReturnValue();

        if (!(original.getContent()
                instanceof TranslatableTextContent content)) {
            return;
        }

        Object[] arguments = content.getArgs().clone();

        if (arguments.length < 2) {
            return;
        }

        if (!(arguments[1] instanceof Text attackerName)) {
            return;
        }

        if (!attackerName.getString().equals(
                player.getDisplayName().getString()
        )) {
            return;
        }

        arguments[1] = Text.literal("Somebody");

        Text anonymousMessage = Text.translatable(
                content.getKey(),
                arguments
        ).setStyle(original.getStyle());

        cir.setReturnValue(anonymousMessage);
    }
}