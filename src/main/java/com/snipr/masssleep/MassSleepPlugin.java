package com.snipr.masssleep;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nonnull;

public class MassSleepPlugin extends JavaPlugin {
    private ScheduledFuture<?> sleepScanTask;
    private static SleepManager sleepManager;
    public MassSleepPlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }
    public static SleepManager getSleepManager() {
        return sleepManager;
    }
    @Override
    protected void setup() {
        sleepManager = new SleepManager();
    }
    @Override
    protected void start() {
        sleepScanTask = HytaleServer.SCHEDULED_EXECUTOR.scheduleAtFixedRate(
            this::tickMassSleep,
            0,
            1,
            TimeUnit.SECONDS
        );
    }

    @Override
    protected void shutdown() {
        if (sleepScanTask != null) {
            sleepScanTask.cancel(false);
            sleepScanTask = null;
        }
    }

    private void tickMassSleep() {
        try {
            World w = Universe.get().getDefaultWorld();
            if (w != null) {
                w.execute(() -> sleepManager.tick(w));
            }
        } catch (Exception ignored) {}
    }
}
