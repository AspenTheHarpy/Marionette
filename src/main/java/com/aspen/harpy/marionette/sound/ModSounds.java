package com.aspen.harpy.marionette.sound;

import com.aspen.harpy.marionette.Marionette;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {

    public static final SoundEvent NEEDLEPOINT_LUNGE =
            registerSound("needlepoint.lunge");

    public static final SoundEvent NEEDLEPOINT_PIERCE =
            registerSound("needlepoint.pierce");

    public static final SoundEvent NEEDLEPOINT_TENSION =
            registerSound("needlepoint.tension");

    public static final SoundEvent NEEDLEPOINT_SNAP =
            registerSound("needlepoint.snap");

    public static final SoundEvent THREADWEAVER_WINDUP =
            registerSound("threadweaver.windup");

    public static final SoundEvent THREADWEAVER_SPIN =
            registerSound("threadweaver.spin");

    public static final SoundEvent THREADWEAVER_IMPACT =
            registerSound("threadweaver.impact");

    public static final SoundEvent GASTER_MASK_EQUIP =
            registerSound("gaster_mask_equip");

    public static final SoundEvent ABILITY_READY =
            registerSound("ability_ready");

    public static final SoundEvent CURTAIN_CALL_BLOCK =
            registerSound("curtain_call.block");

    public static final SoundEvent GRAND_ENTRANCE_DASH =
            registerSound("curtain_call.grand_entrance_dash");

    public static final SoundEvent GRAND_ENTRANCE_HIT =
            registerSound("curtain_call.grand_entrance_hit");

    public static final SoundEvent STRINGS_ATTACHED_LOOP =
            registerSound("curtain_call.strings_attached_loop");

    private static SoundEvent registerSound(String name) {
        Identifier id = new Identifier(
                Marionette.MOD_ID,
                name
        );

        return Registry.register(
                Registries.SOUND_EVENT,
                id,
                SoundEvent.of(id)
        );
    }

    public static void registerSounds() {
    }
}