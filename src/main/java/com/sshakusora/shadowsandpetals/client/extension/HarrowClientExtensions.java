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
 * Plays the raking animation when excavating beach sand with a harrow.
 */
public final class HarrowClientExtensions implements IClientItemExtensions {
    private final ClientItemUseAnimation animation =
            PetalFlowClient.itemAnimations().bind(ModItemUseAnimations.HARROW, ModItems.HARROW);

    @Override
    @Nullable
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return entity instanceof Player player && animation.thirdPersonSession(player, hand, stack) != null
                ? HarrowArmPose.HARROW.getValue() : null;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProgress, float swingProgress) {
        return animation.applyFirstPerson(poseStack, player, arm, stack, partialTick, equipProgress, swingProgress);
    }

    /**
     * The third-person pose added by {@code META-INF/enumextensions.json}. It is two-handed
     * so the supporting arm can join in when the off hand is empty.
     */
    public static final class HarrowArmPose {
        public static final EnumProxy<HumanoidModel.ArmPose> HARROW = new EnumProxy<>(HumanoidModel.ArmPose.class,
                true, PetalFlowArmPoses.transformer(() -> ModItemUseAnimations.HARROW.get()));

        private HarrowArmPose() {
        }
    }
}
