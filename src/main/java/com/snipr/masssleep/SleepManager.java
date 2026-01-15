package com.snipr.masssleep;

import com.hypixel.hytale.builtin.beds.sleep.components.PlayerSleep;
import com.hypixel.hytale.builtin.beds.sleep.components.PlayerSomnolence;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.awt.Color;

public class SleepManager {
    private static final double REQUIRED_RATIO = 0.5;
    private static final double MORNING_DAY_FRACTION = 0.25;
    private static final long SKIP_COOLDOWN_MS = 10_000L;
    private long lastSkipMs = 0L;

    public void tick(World world) {
        if (world == null) return;

        EntityStore entityStore = world.getEntityStore();
        if (entityStore == null) return;

        Store<EntityStore> store = entityStore.getStore();
        if (store == null) return;

        WorldTimeResource time = store.getResource(WorldTimeResource.getResourceType());
        boolean isNight = true;
        if (time != null) {
            int hour = time.getCurrentHour();
            isNight = hour >= 18 || hour < 6;
        }
        if (!isNight) return;

        int onlineInWorld = 0;
        int sleepingInWorld = 0;

        for (PlayerRef p : Universe.get().getPlayers()) {
            if (p == null || !p.isValid()) continue;
            World pw = Universe.get().getWorld(p.getWorldUuid());
            if (pw != world) continue;

            onlineInWorld++;

            PlayerSomnolence somnolence = store.getComponent(
                p.getReference(),
                PlayerSomnolence.getComponentType()
            );
            if (somnolence == null) continue;

            PlayerSleep state = somnolence.getSleepState();
            if (state == null) continue;

            if (!(state instanceof PlayerSleep.FullyAwake)) {
                sleepingInWorld++;
            }
        }

        if (onlineInWorld <= 0 || sleepingInWorld <= 0) return;

        double ratio = (double) sleepingInWorld / (double) onlineInWorld;
        if (ratio < REQUIRED_RATIO) return;

        long now = System.currentTimeMillis();
        if (now - lastSkipMs < SKIP_COOLDOWN_MS) return;
        lastSkipMs = now;

        Message msg = Message.join(
            Message.raw("[Sleep] ").color(Color.GREEN),
            Message.raw("Enough users are sleeping, skipping night").color(Color.WHITE)
        );

        for (PlayerRef p : Universe.get().getPlayers()) {
            if (p == null || !p.isValid()) continue;
            World pw = Universe.get().getWorld(p.getWorldUuid());
            if (pw != world) continue;
            p.sendMessage(msg);
        }

        if (time != null) {
            time.setDayTime(MORNING_DAY_FRACTION, world, store);
        }
    }
}
