package com.visivel.model;

import java.util.concurrent.TimeUnit;
import java.util.function.IntSupplier;

public final class PingGate {
    private static final int THRESHOLD_MS = 60;
    private static final long INTERVAL = TimeUnit.SECONDS.toNanos(15);

    private final IntSupplier latency;
    private long lastCheck;
    private boolean sampled;
    private boolean active;

    public PingGate(IntSupplier latency) {
        this.latency = latency;
    }

    public void tick(long now, boolean enabled) {
        if (!enabled) {
            active = false;
            sampled = false;
            return;
        }
        if (sampled && now - lastCheck < INTERVAL) return;
        active = latency.getAsInt() > THRESHOLD_MS;
        lastCheck = now;
        sampled = true;
    }

    public boolean isActive() {
        return active;
    }
}
