package com.sshakusora.shadowsandpetals.common.block.casementwindow;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public final class CasementWindowSounds {
    private CasementWindowSounds() {
    }

    public static void play(Level level, BlockPos pos, BlockState state, boolean open) {
        if (level.isClientSide() || !(state.getBlock() instanceof CasementWindowBlock window)) {
            return;
        }
        BlockSetType type = window.type();
        // No excluded player: both the operator and nearby observers hear the server broadcast.
        level.playSound(null, pos, open ? type.trapdoorOpen() : type.trapdoorClose(),
                SoundSource.BLOCKS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.1F);
    }
}
