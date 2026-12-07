package com.sshakusora.shadowsandpetals.common.block.casementwindow;

/**
 * Client display state. Packet clocks identify transitions, but never rewind a live animation.
 */
public final class CasementWindowAnimation {
    public static final int DURATION = 12;
    private float previous;
    private float current;
    private float start;
    private boolean target;
    private int elapsed = DURATION;
    private long receivedStartTick = Long.MIN_VALUE;
    private boolean live;

    public CasementWindowAnimation(boolean open) {
        previous = current = start = open ? 1 : 0;
        target = open;
    }

    public void target(boolean open) {
        if (target == open) {
            return;
        }
        start = current;
        previous = current;
        target = open;
        elapsed = 0;
        live = true;
    }

    public void tick() {
        previous = current;
        if (elapsed < DURATION) {
            elapsed++;
            float remaining = 1 - elapsed / (float) DURATION;
            float eased = 1 - remaining * remaining * remaining;
            current = start + ((target ? 1 : 0) - start) * eased;
        }
    }

    public float value(float partialTick) {
        return previous + (current - previous) * Math.clamp(partialTick, 0, 1);
    }

    public boolean settled() {
        return elapsed == DURATION && previous == current;
    }

    public void receive(long startTick) {
        receivedStartTick = Math.max(receivedStartTick, startTick);
    }

    public long receivedStartTick() {
        return receivedStartTick;
    }

    public void initialize(boolean open, boolean animating, boolean clockTarget, long startTick, long now) {
        if (startTick < receivedStartTick) {
            return;
        }
        receive(startTick);
        if (live) {
            return;
        }
        target = open;
        elapsed = animating && clockTarget == open && startTick != Long.MIN_VALUE
                ? Math.clamp(now - startTick, 0, DURATION) : DURATION;
        start = open ? 0 : 1;
        float remaining = 1 - elapsed / (float) DURATION;
        current = open ? 1 - remaining * remaining * remaining : remaining * remaining * remaining;
        previous = current;
    }
}
