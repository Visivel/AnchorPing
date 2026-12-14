package com.visivel.model;

import java.util.LinkedHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public final class AnchorQueue<P, I> {
    public static final int NOT_ANCHOR = -1;
    private static final int UNKNOWN = -2;
    private static final int LIMIT = 32;
    private static final int EXPIRY_TICKS = 100;

    private final LinkedHashMap<P, Pending<I>> entries = new LinkedHashMap<>();
    private final ToIntFunction<I> send;
    private final Consumer<P> confirmed;

    public AnchorQueue(ToIntFunction<I> send, Consumer<P> confirmed) {
        this.send = send;
        this.confirmed = confirmed;
    }

    public void place(P pos, int sequence) {
        entries.putLast(pos, new Pending<>(sequence));
        if (entries.size() > LIMIT) entries.pollFirstEntry();
    }

    public boolean contains(P pos) {
        return entries.containsKey(pos);
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public boolean defer(P pos, I click) {
        var pending = entries.get(pos);
        if (pending == null) return false;
        if (!pending.charging && pending.click == null) pending.click = click;
        return true;
    }

    public void update(P pos, int charges) {
        var pending = entries.get(pos);
        if (pending == null) return;
        pending.charges = charges;
        if (finish(pos, pending)) entries.remove(pos);
    }

    public void ack(int sequence) {
        if (entries.isEmpty()) return;
        var iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var pending = entry.getValue();
            if (sequence < pending.sequence) continue;
            pending.acked = true;
            if (finish(entry.getKey(), pending)) iterator.remove();
        }
    }

    private boolean finish(P pos, Pending<I> pending) {
        if (!pending.acked || pending.charges == UNKNOWN) return false;
        if (pending.charging) {
            if (pending.charges == 1) confirmed.accept(pos);
            return true;
        }
        if (pending.charges != 0 || pending.click == null) return true;
        int sequence = send.applyAsInt(pending.click);
        if (sequence <= pending.sequence) return true;
        pending.startCharge(sequence);
        return false;
    }

    public void tick(Predicate<I> valid) {
        var iterator = entries.values().iterator();
        while (iterator.hasNext()) {
            var pending = iterator.next();
            if (++pending.age >= EXPIRY_TICKS) iterator.remove();
            else if (pending.click != null && !valid.test(pending.click)) pending.click = null;
        }
    }

    public void clear() {
        entries.clear();
    }

    private static final class Pending<I> {
        private int sequence;
        private int charges = UNKNOWN;
        private int age;
        private boolean acked;
        private boolean charging;
        private I click;

        Pending(int sequence) {
            this.sequence = sequence;
        }

        void startCharge(int sequence) {
            this.sequence = sequence;
            charging = true;
            click = null;
            charges = UNKNOWN;
            acked = false;
            age = 0;
        }
    }
}
