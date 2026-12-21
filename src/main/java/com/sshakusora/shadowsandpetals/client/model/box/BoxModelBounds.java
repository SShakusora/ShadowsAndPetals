package com.sshakusora.shadowsandpetals.client.model.box;

/**
 * Model-space bounds measured from baked block-model quads.
 */
public record BoxModelBounds(float minX, float minY, float minZ,
                             float maxX, float maxY, float maxZ) {
    public float centerX() {
        return (this.minX + this.maxX) * 0.5F;
    }

    public float centerY() {
        return (this.minY + this.maxY) * 0.5F;
    }

    public float centerZ() {
        return (this.minZ + this.maxZ) * 0.5F;
    }
}
