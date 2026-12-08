package com.sshakusora.shadowsandpetals.client.renderer.vanity;

import net.minecraft.util.Mth;

/**
 * View-dependent, quantized silver colours shared by both parts of the mirror.
 */
final class VanityMirrorAppearance {
    private static final float MAX_LOOK_SHIFT = 0.08F;
    private static final float FULL_HIGHLIGHT_ALIGNMENT = 0.95F;
    private static final int[] PALETTE = {
            0xFF697587, 0xFF818D9E, 0xFF99A8B6, 0xFFB1C2CA,
            0xFFC9DADF, 0xFFDFEBEB, 0xFFF4F7EF
    };

    private VanityMirrorAppearance() {
    }

    static View view(double x, double y, double z, double lookX, double lookY, double lookZ) {
        double length = Math.sqrt(x * x + y * y + z * z);
        if (length < 1.0E-6) {
            return new View(0, 0, 0);
        }
        float horizontal = (float) (x / length);
        float vertical = (float) (y / length);
        float grazing = 1 - (float) Mth.clamp(-z / length, 0, 1);
        float positionShift = horizontal * 0.65F + vertical * 0.25F;
        double lookLength = Math.sqrt(lookX * lookX + lookY * lookY + lookZ * lookZ);
        if (lookLength < 1.0E-6) {
            return new View(positionShift, grazing * grazing * 0.12F, 0);
        }
        lookX /= lookLength;
        lookY /= lookLength;
        lookZ /= lookLength;
        // The direction towards the mirror is the negative of its view vector.
        double alignment = -(lookX * x + lookY * y + lookZ * z) / length;
        float strength = smoothStep((float) alignment / FULL_HIGHLIGHT_ALIGNMENT);
        float lookShift = Mth.clamp((float) ((lookX + horizontal) * 0.07
                + (lookY + vertical) * 0.035), -MAX_LOOK_SHIFT, MAX_LOOK_SHIFT);
        return new View(positionShift + lookShift * strength, grazing * grazing * 0.12F, strength);
    }

    static int color(float x, float y, View view) {
        // Use the whole mirror's physical plane, including the narrow top strip.
        float horizontal = (x - 8.0F / 16) / (11.0F / 16);
        float vertical = (y - 1.0F / 16) / (12.0F / 16);
        float diagonal = horizontal + vertical * 0.55F - 0.25F - view.shift();
        // Looking away only disables the bands; the opaque base and grazing tone remain.
        float highlight = view.highlightStrength() > 0
                ? (band(diagonal, 0.11F) * 0.42F
                + band(diagonal - 0.27F, 0.045F) * 0.18F) * view.highlightStrength() : 0;
        float brightness = 0.28F + vertical * 0.24F + highlight + view.grazing();
        int index = Mth.clamp(Math.round(brightness * (PALETTE.length - 1)), 0, PALETTE.length - 1);
        return PALETTE[index];
    }

    private static float band(float distance, float width) {
        return smoothStep(1 - Math.abs(distance) / width);
    }

    private static float smoothStep(float value) {
        float strength = Mth.clamp(value, 0, 1);
        return strength * strength * (3 - 2 * strength);
    }

    record View(float shift, float grazing, float highlightStrength) {
    }
}
