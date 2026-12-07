package com.sshakusora.shadowsandpetals.client.model.raw_concrete;

import com.sshakusora.shadowsandpetals.client.ct.CTContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class RawConcreteConnections {
    private RawConcreteConnections() {
    }

    public static CTContext context(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face) {
        FaceAxes axes = axes(face);
        Direction up = axes.up();
        Direction right = axes.right();
        boolean top = connects(level, pos, state, pos.relative(up), face);
        boolean bottom = connects(level, pos, state, pos.relative(up.getOpposite()), face);
        boolean left = connects(level, pos, state, pos.relative(right.getOpposite()), face);
        boolean rightConnected = connects(level, pos, state, pos.relative(right), face);
        return new CTContext(top, bottom, left, rightConnected,
                top && left && connects(level, pos, state, pos.relative(up).relative(right.getOpposite()), face),
                top && rightConnected && connects(level, pos, state, pos.relative(up).relative(right), face),
                bottom && left && connects(level, pos, state, pos.relative(up.getOpposite()).relative(right.getOpposite()), face),
                bottom && rightConnected && connects(level, pos, state, pos.relative(up.getOpposite()).relative(right), face));
    }

    static FaceAxes axes(Direction face) {
        return switch (face) {
            case DOWN -> new FaceAxes(Direction.SOUTH, Direction.EAST);
            case UP -> new FaceAxes(Direction.NORTH, Direction.EAST);
            case NORTH -> new FaceAxes(Direction.UP, Direction.WEST);
            case SOUTH -> new FaceAxes(Direction.UP, Direction.EAST);
            case WEST -> new FaceAxes(Direction.UP, Direction.SOUTH);
            case EAST -> new FaceAxes(Direction.UP, Direction.NORTH);
        };
    }

    private static boolean connects(BlockAndTintGetter level, BlockPos pos, BlockState state,
                                    BlockPos otherPos, Direction face) {
        BlockState other = level.getBlockState(otherPos);
        BlockState appearance = other.getAppearance(level, otherPos, face, state, pos);
        // The registered block, not its texture property, defines the connection group.
        if (appearance.getBlock() != state.getBlock()) {
            return false;
        }
        BlockPos blockingPos = otherPos.relative(face);
        BlockState blocking = level.getBlockState(blockingPos);
        if (!Block.isFaceFull(blocking.getShape(level, blockingPos), face.getOpposite())) {
            return true;
        }
        return blocking.getAppearance(level, blockingPos, face, state, otherPos).getBlock() != state.getBlock();
    }

    record FaceAxes(Direction up, Direction right) {
    }
}
