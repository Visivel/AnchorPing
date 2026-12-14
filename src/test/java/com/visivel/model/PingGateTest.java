package com.visivel.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PingGateTest {
    private static final long INTERVAL = TimeUnit.SECONDS.toNanos(15);

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 59, 60, 61, 200})
    void checksThreshold(int latency) {
        var gate = new PingGate(() -> latency);
        assertFalse(gate.isActive());
        gate.tick(0, true);
        assertEquals(latency > 60, gate.isActive());
    }

    @Test
    void checksEvery15Seconds() {
        var samples = new ArrayDeque<>(List.of(40, 90, 60));
        var gate = new PingGate(samples::removeFirst);
        gate.tick(0, true);
        gate.tick(INTERVAL - 1, true);
        assertFalse(gate.isActive());
        assertEquals(2, samples.size());
        gate.tick(INTERVAL, true);
        gate.tick(2 * INTERVAL - 1, true);
        assertTrue(gate.isActive());
        assertEquals(1, samples.size());
        gate.tick(2 * INTERVAL, true);
        assertFalse(gate.isActive());
        assertTrue(samples.isEmpty());
    }

    @Test
    void handlesMissingPing() {
        var latency = new AtomicInteger(100);
        var gate = new PingGate(latency::get);
        gate.tick(0, true);
        assertTrue(gate.isActive());
        latency.set(-1);
        gate.tick(INTERVAL, true);
        assertFalse(gate.isActive());
    }

    @Test
    void respectsToggle() {
        var samples = new ArrayDeque<>(List.of(90, 40));
        var gate = new PingGate(samples::removeFirst);
        gate.tick(0, true);
        assertTrue(gate.isActive());
        gate.tick(1, false);
        assertFalse(gate.isActive());
        assertEquals(1, samples.size());
        gate.tick(2, true);
        assertFalse(gate.isActive());
        assertTrue(samples.isEmpty());
    }
}
