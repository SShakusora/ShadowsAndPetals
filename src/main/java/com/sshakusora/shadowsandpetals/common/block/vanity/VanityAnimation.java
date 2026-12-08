package com.sshakusora.shadowsandpetals.common.block.vanity;

import net.minecraft.util.Mth;

/**
 * Shared clock-based animation, including initial snapshots for newly tracking clients.
 */
public final class VanityAnimation {
    private VanityAnimation() {
    }

    public static float sample(float from, float target, long startTick, int duration, double tick) {
        if (duration <= 0) {
            return target;
        }
        float progress = Mth.clamp((float) ((tick - startTick) / duration), 0, 1);
        float remaining = 1 - progress;
        // The legacy drawer eases out while opening and eases in while closing.
        float eased = target < from ? progress * progress * progress : 1 - remaining * remaining * remaining;
        return Mth.lerp(eased, from, target);
    }

    public static int duration(float from, float target, float fullTravel) {
        return Math.max(1, Mth.ceil(9 * Math.abs(target - from) / fullTravel));
    }
}
