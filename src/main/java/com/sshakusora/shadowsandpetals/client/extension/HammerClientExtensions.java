package com.sshakusora.shadowsandpetals.client.extension;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.petalflow.client.PetalFlowClient;
import com.sshakusora.petalflow.client.itemanimation.ClientItemUseAnimation;
import com.sshakusora.petalflow.client.itemanimation.PetalFlowArmPoses;
import com.sshakusora.shadowsandpetals.init.ModItemUseAnimations;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * Plays the carving animation. The hammer drives it, and the chisel shares these
 * extensions so that the supporting hand follows along.
 */
public final class HammerClientExtensions implements IClientItemExtensions {
    private final ClientItemUseAnimation animation =
            PetalFlowClient.itemAnimations().bind(ModItemUseAnimations.HAMMER, ModItems.HAMMER);

    @Override
    @Nullable
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return entity instanceof Player player && animation.thirdPersonSession(player, hand, stack) != null
                ? HammerArmPose.HAMMER.getValue() : null;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProgress, float swingProgress) {
        return animation.applyFirstPerson(poseStack, player, arm, stack, partialTick, equipProgress, swingProgress);
    }

    /**
     * The third-person pose added by {@code META-INF/enumextensions.json}. It is two-handed
     * because the animation also moves the arm holding the chisel.
     */
    public static final class HammerArmPose {
        public static final EnumProxy<HumanoidModel.ArmPose> HAMMER = new EnumProxy<>(HumanoidModel.ArmPose.class,
                true, PetalFlowArmPoses.transformer(() -> ModItemUseAnimations.HAMMER.get()));

        private HammerArmPose() {
        }
    }
}
