package com.sshakusora.shadowsandpetals.client.connectedtexture;

/**
 * Connections in texture space; a corner needs both adjoining edges.
 */
public record CTContext(boolean up, boolean down, boolean left, boolean right,
                        boolean topLeft, boolean topRight, boolean bottomLeft, boolean bottomRight) {
    public CTContext {
        topLeft &= up && left;
        topRight &= up && right;
        bottomLeft &= down && left;
        bottomRight &= down && right;
    }
}
