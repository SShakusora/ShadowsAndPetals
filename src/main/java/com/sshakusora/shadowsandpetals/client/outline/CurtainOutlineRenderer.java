package com.sshakusora.shadowsandpetals.client.outline;

import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

/**
 * Renders a single outer bounding box for idle curtains and hides it while animating.
 */
public final class CurtainOutlineRenderer {
    private CurtainOutlineRenderer() {
    }

    public static boolean render(BlockState state, RenderHighlightEvent.Block event) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return false;
        }
        BlockPos pos = event.getTarget().getBlockPos();
        if (AbstractCurtainBlock.isAnimating(level, pos, state)) {
            return true;
        }
        CollisionContext context = minecraft.player == null
                ? CollisionContext.empty()
                : CollisionContext.of(minecraft.player);
        VoxelShape shape = state.getShape(level, pos, context);
        if (shape.isEmpty()) {
            return true;
        }
        Vec3 cam = event.getCamera().getPosition();
        AABB box = shape.bounds().move(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
        LevelRenderer.renderLineBox(
                event.getPoseStack(),
                event.getMultiBufferSource().getBuffer(RenderType.lines()),
                box,
                0.0F, 0.0F, 0.0F, 0.4F
        );
        return true;
    }
}
