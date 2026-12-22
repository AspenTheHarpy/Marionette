package com.aspen.harpy.marionette.mixin;

import com.aspen.harpy.marionette.item.custom.PuppeteersCloakItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerMixin {

    @Shadow
    public abstract Slot getSlot(int index);

    @Shadow
    public abstract ItemStack getCursorStack();

    @Shadow
    public abstract void sendContentUpdates();

    @Inject(
            method = "onSlotClick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void marionette$toggleCloakHood(
            int slotIndex,
            int button,
            SlotActionType actionType,
            PlayerEntity player,
            CallbackInfo ci
    ) {
        if (actionType != SlotActionType.QUICK_MOVE) {
            return;
        }

        if (button != 1 || slotIndex < 0) {
            return;
        }

        if (!getCursorStack().isEmpty()) {
            return;
        }

        ScreenHandler handler = (ScreenHandler) (Object) this;

        if (slotIndex >= handler.slots.size()) {
            return;
        }

        Slot slot = getSlot(slotIndex);
        ItemStack stack = slot.getStack();

        if (!(stack.getItem() instanceof PuppeteersCloakItem)) {
            return;
        }

        PuppeteersCloakItem.toggleHood(stack);
        slot.markDirty();

        if (!player.getWorld().isClient) {
            player.playSound(
                    SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
                    0.7F,
                    1.2F
            );

            sendContentUpdates();
        }

        ci.cancel();
    }
}