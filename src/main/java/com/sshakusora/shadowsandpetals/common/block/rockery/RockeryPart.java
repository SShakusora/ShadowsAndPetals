package com.sshakusora.shadowsandpetals.common.block.rockery;

/**
 * One block of a rockery structure.
 */
public record RockeryPart(RockeryDimensions dimensions, int index) {
    public static final RockeryPart DEFAULT = new RockeryPart(RockeryDimensions.SMALLEST, 0);

    public RockeryPart {
        if (index < 0 || index >= dimensions.partCount()) {
            index = 0;
        }
    }
}
