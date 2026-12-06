package com.sshakusora.shadowsandpetals.client.model.hedge;

import com.sshakusora.shadowsandpetals.common.blockentity.HedgeBlockEntity;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

/**
 * Uses the hedge's stored foliage state for its block destruction particles.
 */
public final class HedgeBlockClientExtensions implements IClientBlockExtensions {
    @Override
    public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
        if (!(level.getBlockEntity(pos) instanceof HedgeBlockEntity hedge)) {
            // Linked-half cleanup can deliver another break event after the
            // block entity is gone. Do not use the placeholder model for it.
            return true;
        }

        BlockState leavesState = hedge.getMaterials().leavesBlock().defaultBlockState();
        manager.destroy(pos, leavesState);
        return true;
    }
}
