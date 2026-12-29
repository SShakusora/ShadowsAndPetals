package com.sshakusora.shadowsandpetals.common.util;

/**
 * Client-side cubic ease-out transition state shared by animated toggleable blocks.
 * Packet clocks identify transitions without rewinding an active local animation.
 */
public final class ToggleTransitionAnimation {
    private final int duration;
    private float previous;
    private float current;
    private float start;
    private boolean target;
    private int elapsed;
    private long receivedStartTick = Long.MIN_VALUE;
    private boolean live;

    public ToggleTransitionAnimation(int duration, boolean initialOpen) {
        this.duration = duration;
        this.elapsed = duration;
        this.previous = this.current = this.start = initialOpen ? 1.0F : 0.0F;
        this.target = initialOpen;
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
        if (elapsed < duration) {
            elapsed++;
            float remaining = 1.0F - elapsed / (float) duration;
            float eased = 1.0F - remaining * remaining * remaining;
            current = start + ((target ? 1.0F : 0.0F) - start) * eased;
        }
    }

    public float value(float partialTick) {
        return previous + (current - previous) * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    public boolean settled() {
        return elapsed == duration && previous == current;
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
                ? (int) Math.clamp(now - startTick, 0L, duration)
                : duration;
        start = open ? 0.0F : 1.0F;
        float remaining = 1.0F - elapsed / (float) duration;
        current = open ? 1.0F - remaining * remaining * remaining : remaining * remaining * remaining;
        previous = current;
    }
}
