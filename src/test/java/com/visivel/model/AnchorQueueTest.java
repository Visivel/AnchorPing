package com.visivel.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static com.visivel.model.AnchorQueue.NOT_ANCHOR;
import static org.junit.jupiter.api.Assertions.*;

class AnchorQueueTest {
    private final List<String> sends = new ArrayList<>();
    private final List<Integer> confirmed = new ArrayList<>();
    private final AnchorQueue<Integer, String> pending = new AnchorQueue<>(click -> {
        sends.add(click);
        return 100 + sends.size();
    }, confirmed::add);

    private void click() {
        pending.place(1, 10);
        assertTrue(pending.defer(1, "glowstone"));
    }

    @Test
    void ackNeedsState() {
        click();
        pending.ack(10);
        pending.update(2, 0);
        assertTrue(sends.isEmpty());
        pending.update(1, 0);
        assertEquals(List.of("glowstone"), sends);
        pending.ack(101);
        assertTrue(confirmed.isEmpty());
        pending.update(1, 1);
        assertEquals(List.of(1), confirmed);
        assertTrue(pending.isEmpty());
    }

    @Test
    void usesLatestUpdate() {
        click();
        pending.update(1, 1);
        pending.update(1, NOT_ANCHOR);
        pending.ack(9);
        pending.update(1, 0);
        assertTrue(sends.isEmpty());
        pending.ack(15);
        assertEquals(List.of("glowstone"), sends);
        pending.update(1, 1);
        pending.ack(100);
        assertTrue(confirmed.isEmpty());
        pending.ack(101);
        assertEquals(List.of(1), confirmed);
    }

    @ParameterizedTest
    @ValueSource(ints = {NOT_ANCHOR, 1, 2, 4})
    void rejectsBadPlacement(int charges) {
        click();
        pending.update(1, 0);
        pending.update(1, charges);
        pending.ack(10);
        pending.update(1, 0);
        assertTrue(sends.isEmpty());
        assertTrue(pending.isEmpty());
    }

    @Test
    void rejectsAfterAck() {
        click();
        pending.ack(10);
        pending.update(1, NOT_ANCHOR);
        pending.update(1, 0);
        assertTrue(sends.isEmpty());
        assertTrue(pending.isEmpty());
    }

    @Test
    void mergesClicks() {
        click();
        assertTrue(pending.defer(1, "again"));
        pending.update(1, 0);
        pending.ack(10);
        assertTrue(pending.defer(1, "in flight"));
        pending.ack(10);
        pending.update(1, 1);
        pending.ack(101);
        pending.ack(101);
        assertEquals(List.of("glowstone"), sends);
        assertEquals(List.of(1), confirmed);
        assertFalse(pending.defer(1, "vanilla"));
    }

    @ParameterizedTest
    @ValueSource(ints = {NOT_ANCHOR, 0, 2, 4})
    void requiresOneCharge(int charges) {
        click();
        pending.update(1, 0);
        pending.ack(10);
        pending.update(1, charges);
        pending.ack(101);
        assertTrue(confirmed.isEmpty());
        assertEquals(1, sends.size());
        assertTrue(pending.isEmpty());
    }

    @Test
    void ignoresOtherBlocks() {
        pending.place(1, 10);
        assertFalse(pending.defer(2, "neighbor"));
        pending.update(1, 0);
        pending.ack(10);
        assertFalse(pending.defer(1, "after confirmation"));
        assertTrue(sends.isEmpty());
    }

    @Test
    void isolatesPositions() {
        click();
        pending.place(2, 14);
        pending.defer(2, "second");
        pending.update(2, 0);
        pending.update(1, 0);
        pending.ack(12);
        assertEquals(List.of("glowstone"), sends);
        pending.ack(14);
        assertEquals(List.of("glowstone", "second"), sends);
        pending.update(2, 1);
        pending.update(1, 1);
        pending.ack(102);
        assertEquals(List.of(1, 2), confirmed);
    }

    @Test
    void replacesOldPlacement() {
        click();
        pending.update(1, 0);
        pending.place(1, 11);
        pending.defer(1, "new");
        pending.ack(10);
        pending.ack(11);
        assertTrue(sends.isEmpty());
        pending.update(1, 0);
        assertEquals(List.of("new"), sends);
    }

    @Test
    void evictsOldest() {
        for (int pos = 1; pos <= 32; pos++) pending.place(pos, pos);
        pending.place(1, 33);
        pending.place(33, 34);
        assertTrue(pending.contains(1));
        assertFalse(pending.contains(2));
        assertTrue(pending.contains(33));
    }

    @Test
    void dropsStaleClick() {
        click();
        pending.tick(i -> false);
        pending.tick(i -> true);
        pending.update(1, 0);
        pending.ack(10);
        assertTrue(sends.isEmpty());
    }

    @Test
    void expiresWithoutSending() {
        click();
        pending.ack(10);
        for (int i = 0; i < 100; i++) pending.tick(intent -> true);
        assertTrue(pending.isEmpty());
        pending.update(1, 0);
        assertTrue(sends.isEmpty());
    }

    @Test
    void clearsFailedCharge() {
        var rejected = new AnchorQueue<Integer, String>(i -> -1, p -> fail("unexpected confirmation"));
        rejected.place(1, 1);
        rejected.defer(1, "click");
        rejected.update(1, 0);
        rejected.ack(1);
        assertTrue(rejected.isEmpty());
    }
}
