package com.sshakusora.shadowsandpetals.client.item;

import com.sshakusora.petalflow.client.itemanimation.PetalFlowArmPoses;
import com.sshakusora.shadowsandpetals.init.ModItemUseAnimations;
import net.minecraft.client.model.HumanoidModel;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * The third-person pose added by {@code META-INF/enumextensions.json}. It is two-handed
 * because the animation also moves the arm holding the chisel.
 */
public final class HammerArmPose {
    public static final EnumProxy<HumanoidModel.ArmPose> HAMMER = new EnumProxy<>(HumanoidModel.ArmPose.class,
            true, PetalFlowArmPoses.transformer(() -> ModItemUseAnimations.HAMMER.get()));

    private HammerArmPose() {
    }
}
