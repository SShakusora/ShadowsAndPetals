package com.sshakusora.shadowsandpetals.client.creativetab;

/**
 * A per-menu clock, independent of shared atlas sprite tickers. Hidden/paused time is discarded.
 */
public final class BannerAnimation {
    private long lastTime = -1;
    private long elapsed;
    private boolean wasPlaying;

    public int frame(long now, boolean playing, int frameCount, int frameTimeTicks) {
        if (lastTime >= 0 && playing && wasPlaying) {
            elapsed += Math.clamp(now - lastTime, 0, 250);
        }
        lastTime = now;
        wasPlaying = playing;
        return (int) (elapsed / (frameTimeTicks * 50L) % frameCount);
    }
}
