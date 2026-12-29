package com.sshakusora.shadowsandpetals.common.block.curtain;

import java.util.List;

/**
 * Single source of truth for curtain panel pivots, open-pose transforms
 * (in model pixels and degrees, Minecraft/PoseStack space), and source model
 * element counts. Shared by both runtime geometry baking and BER rendering.
 */
public final class CurtainKinematics {
    public static final int UPPER_ELEMENT_COUNT = 10;
    public static final int LOWER_ELEMENT_COUNT = 4;
    public static final int LARGE_ELEMENT_COUNT = 27;

    public static final List<PanelSpec> SMALL_RIGHT = List.of(
            new PanelSpec(2.50104D, 6.5D, 14.50523D, -2.0D, 67.5D),
            new PanelSpec(6.73775D, 6.5D, 14.50523D, -5.2378D, -67.5D),
            new PanelSpec(10.51253D, 6.5D, 14.69657D, -8.0D, 67.5D),
            new PanelSpec(13.82536D, 6.5D, 14.69657D, -10.3254D, -67.5D)
    );
    public static final List<PanelSpec> SMALL_LEFT = SMALL_RIGHT.stream()
            .map(right -> new PanelSpec(
                    16.0D - right.pivotX(),
                    right.pivotY(),
                    right.pivotZ(),
                    -right.openTx(),
                    -right.openRy()))
            .toList();

    public static final List<PanelSpec> LARGE_RIGHT = List.of(
            new PanelSpec(-12.49896D, 16.0D, 14.50523D, -2.0D, 67.5D),
            new PanelSpec(-8.26225D, 16.0D, 14.50523D, -5.2377D, -67.5D),
            new PanelSpec(-4.48748D, 16.0D, 14.69657D, -8.0D, 67.5D),
            new PanelSpec(-1.18385D, 16.0D, 14.69276D, -10.3254D, -67.5D),
            new PanelSpec(2.59093D, 16.0D, 14.50142D, -13.0899D, 67.5D),
            new PanelSpec(6.82764D, 16.0D, 14.50142D, -16.3277D, -67.5D),
            new PanelSpec(10.60241D, 16.0D, 14.69276D, -19.09D, 67.5D),
            new PanelSpec(13.90604D, 16.0D, 14.68895D, -21.421D, -67.5D)
    );
    public static final List<PanelSpec> LARGE_LEFT = LARGE_RIGHT.stream()
            .map(right -> new PanelSpec(
                    -right.pivotX(),
                    right.pivotY(),
                    right.pivotZ(),
                    -right.openTx(),
                    -right.openRy()))
            .toList();

    private CurtainKinematics() {
    }

    public static List<PanelSpec> smallPanels(boolean left) {
        return left ? SMALL_LEFT : SMALL_RIGHT;
    }

    public static List<PanelSpec> largePanels(boolean left) {
        return left ? LARGE_LEFT : LARGE_RIGHT;
    }

    public record PanelSpec(
            double pivotX,
            double pivotY,
            double pivotZ,
            double openTx,
            double openRy
    ) {
    }
}
