package com.sshakusora.shadowsandpetals.common.seed.planting;

/**
 * Result of evaluating a planting interceptor chain.
 */
public enum PlantingResult {
    ALLOW,
    DENY;

    public boolean isAllowed() {
        return this == ALLOW;
    }
}
