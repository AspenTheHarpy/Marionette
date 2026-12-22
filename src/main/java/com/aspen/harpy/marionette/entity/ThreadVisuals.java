package com.aspen.harpy.marionette.entity;

import com.aspen.harpy.marionette.entity.custom.ThreadEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ThreadVisuals {

    private static final Map<UUID, List<ThreadEntity>> THREADS =
            new HashMap<>();

    private static final Map<UUID, List<ThreadEntity>> FIXED_THREADS =
            new HashMap<>();

    public static void hit(
            PlayerEntity player,
            LivingEntity target
    ) {

        if (!target.isAlive()) {
            return;
        }

        List<ThreadEntity> list = THREADS.computeIfAbsent(
                player.getUuid(),
                uuid -> new ArrayList<>()
        );

        LivingEntity previous = player;

        if (!list.isEmpty()
                && list.get(list.size() - 1).second()
                instanceof LivingEntity last
                && last.isAlive()) {

            previous = last;
        }

        ThreadEntity thread = new ThreadEntity(
                ModEntities.THREAD,
                player.getWorld()
        );

        thread.connect(previous, target);

        if (player.getWorld().spawnEntity(thread)) {

            list.add(thread);
        }
    }

    public static void tension(PlayerEntity player) {

        THREADS.getOrDefault(
                player.getUuid(),
                List.of()
        ).forEach(ThreadEntity::tension);
    }

    public static void snap(PlayerEntity player) {

        List<ThreadEntity> list =
                THREADS.remove(player.getUuid());

        if (list != null) {

            list.forEach(ThreadEntity::snap);
        }
    }

    public static void cancel(PlayerEntity player) {

        List<ThreadEntity> list =
                THREADS.remove(player.getUuid());

        if (list != null) {

            list.forEach(ThreadEntity::discard);
        }
    }

    public static void createFixed(
            PlayerEntity player,
            Vec3d start,
            Vec3d end
    ) {

        if (player.getWorld().isClient) {
            return;
        }

        if (start.squaredDistanceTo(end) < 0.00001) {
            return;
        }

        ThreadEntity thread = new ThreadEntity(
                ModEntities.THREAD,
                player.getWorld()
        );

        thread.connect(start, end);

        if (player.getWorld().spawnEntity(thread)) {

            FIXED_THREADS.computeIfAbsent(
                    player.getUuid(),
                    uuid -> new ArrayList<>()
            ).add(thread);
        }
    }

    public static void tensionFixed(
            PlayerEntity player,
            int duration
    ) {

        FIXED_THREADS.getOrDefault(
                player.getUuid(),
                List.of()
        ).forEach(thread -> thread.tension(duration));
    }

    public static void snapFixed(PlayerEntity player) {

        List<ThreadEntity> list =
                FIXED_THREADS.remove(player.getUuid());

        if (list != null) {

            list.forEach(ThreadEntity::snap);
        }
    }

    public static void cancelFixed(PlayerEntity player) {

        List<ThreadEntity> list =
                FIXED_THREADS.remove(player.getUuid());

        if (list != null) {

            list.forEach(ThreadEntity::discard);
        }
    }
}