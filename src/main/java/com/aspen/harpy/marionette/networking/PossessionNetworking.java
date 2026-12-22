package com.aspen.harpy.marionette.networking;

import com.aspen.harpy.marionette.ability.Possession;
import com.aspen.harpy.marionette.ability.PossessionMovement;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class PossessionNetworking {

    public static final Identifier START_POSSESSION =
            new Identifier("marionette", "start_possession");

    public static final Identifier END_POSSESSION =
            new Identifier("marionette", "end_possession");

    public static final Identifier ROTATE_POSSESSION =
            new Identifier("marionette", "rotate_possession");

    public static final Identifier RELEASE_POSSESSION =
            new Identifier("marionette", "release_possession");

    public static final Identifier MOVE_POSSESSION =
            new Identifier("marionette", "move_possession");

    public static void register() {

        // Rotation
        ServerPlayNetworking.registerGlobalReceiver(
                ROTATE_POSSESSION,
                (server, player, handler, buffer, responseSender) -> {

                    float yaw = buffer.readFloat();
                    float pitch = buffer.readFloat();

                    if (!Float.isFinite(yaw)
                            || !Float.isFinite(pitch)) {
                        return;
                    }

                    server.execute(() -> {

                        MobEntity target = Possession.getTarget(player);

                        if (target == null
                                || !target.isAlive()
                                || target.getWorld() != player.getWorld()) {
                            return;
                        }

                        float safeYaw = MathHelper.wrapDegrees(yaw);

                        float safePitch = MathHelper.clamp(
                                pitch, -90.0f, 90.0f
                        );

                        target.setYaw(safeYaw);
                        target.setPitch(safePitch);
                        target.setHeadYaw(safeYaw);
                        target.setBodyYaw(safeYaw);
                    });
                }
        );

        // Movement
        ServerPlayNetworking.registerGlobalReceiver(
                MOVE_POSSESSION,
                (server, player, handler, buffer, responseSender) -> {

                    float forward = buffer.readFloat();
                    float sideways = buffer.readFloat();

                    boolean jumping = buffer.readBoolean();
                    boolean descending = buffer.readBoolean();

                    server.execute(() -> {

                        PossessionMovement.move(
                                player,
                                forward,
                                sideways,
                                jumping,
                                descending
                        );
                    });
                }
        );

        // Release
        ServerPlayNetworking.registerGlobalReceiver(
                RELEASE_POSSESSION,
                (server, player, handler, buffer, responseSender) -> {

                    server.execute(() -> Possession.release(player));
                }
        );
    }

    public static void start(
            ServerPlayerEntity player,
            MobEntity target
    ) {

        PacketByteBuf buffer = PacketByteBufs.create();

        buffer.writeInt(target.getId());

        ServerPlayNetworking.send(
                player,
                START_POSSESSION,
                buffer
        );
    }

    public static void end(ServerPlayerEntity player) {

        ServerPlayNetworking.send(
                player,
                END_POSSESSION,
                PacketByteBufs.empty()
        );
    }
}