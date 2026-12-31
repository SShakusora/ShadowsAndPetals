package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

public class SamonBlock extends Block {
    public static final MapCodec<SamonBlock> CODEC = simpleCodec(SamonBlock::new);

    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    public SamonBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(SHAPE, Shape.STRAIGHT_X));
    }

    private static boolean isSamon(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof SamonBlock;
    }

    @Override
    protected MapCodec<SamonBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(SHAPE, Shape.fromAxis(context.getHorizontalDirection().getAxis()));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(SHAPE, state.getValue(SHAPE).rotate(rotation));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(SHAPE, state.getValue(SHAPE).mirror(mirror));
    }

    public BlockState getStateForConnections(BlockGetter level, BlockPos pos) {
        boolean north = isSamon(level, pos.north());
        boolean east = isSamon(level, pos.east());
        boolean south = isSamon(level, pos.south());
        boolean west = isSamon(level, pos.west());

        if (north && south) {
            return defaultBlockState().setValue(SHAPE, Shape.STRAIGHT_Z);
        }
        if (east && west) {
            return defaultBlockState().setValue(SHAPE, Shape.STRAIGHT_X);
        }

        if (south && east) {
            return defaultBlockState().setValue(SHAPE, Shape.CORNER_SOUTH);
        }
        if (south && west) {
            return defaultBlockState().setValue(SHAPE, Shape.CORNER_WEST);
        }
        if (north && west) {
            return defaultBlockState().setValue(SHAPE, Shape.CORNER_NORTH);
        }
        if (north && east) {
            return defaultBlockState().setValue(SHAPE, Shape.CORNER_EAST);
        }

        if (north || south) {
            return defaultBlockState().setValue(SHAPE, Shape.STRAIGHT_Z);
        }
        if (east || west) {
            return defaultBlockState().setValue(SHAPE, Shape.STRAIGHT_X);
        }

        return defaultBlockState();
    }

    public enum Shape implements StringRepresentable {
        STRAIGHT_X("straight_x", 0, false, Direction.Axis.X, null),
        STRAIGHT_Z("straight_z", 90, false, Direction.Axis.Z, null),
        CORNER_NORTH("corner_north", 0, true, null, Direction.NORTH),
        CORNER_EAST("corner_east", 90, true, null, Direction.EAST),
        CORNER_SOUTH("corner_south", 180, true, null, Direction.SOUTH),
        CORNER_WEST("corner_west", 270, true, null, Direction.WEST),
        PLAIN("plain", 0, false, null, null);

        private final String serializedName;
        private final int rotationY;
        private final boolean corner;
        private final @Nullable Direction.Axis straightAxis;
        private final @Nullable Direction cornerDirection;

        Shape(
                String serializedName,
                int rotationY,
                boolean corner,
                @Nullable Direction.Axis straightAxis,
                @Nullable Direction cornerDirection
        ) {
            this.serializedName = serializedName;
            this.rotationY = rotationY;
            this.corner = corner;
            this.straightAxis = straightAxis;
            this.cornerDirection = cornerDirection;
        }

        public static Shape fromAxis(Direction.Axis axis) {
            return axis == Direction.Axis.Z ? STRAIGHT_Z : STRAIGHT_X;
        }

        private static Shape fromCornerDirection(Direction direction) {
            return switch (direction) {
                case EAST -> CORNER_EAST;
                case SOUTH -> CORNER_SOUTH;
                case WEST -> CORNER_WEST;
                default -> CORNER_NORTH;
            };
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }

        public boolean isCorner() {
            return corner;
        }

        public @Nullable Direction.Axis straightAxis() {
            return straightAxis;
        }

        public int rotationY() {
            return rotationY;
        }

        public Shape rotate(Rotation rotation) {
            if (straightAxis != null) {
                return switch (rotation) {
                    case CLOCKWISE_90, COUNTERCLOCKWISE_90 -> this == STRAIGHT_X ? STRAIGHT_Z : STRAIGHT_X;
                    default -> this;
                };
            }
            if (cornerDirection != null) {
                return fromCornerDirection(rotation.rotate(cornerDirection));
            }
            return this;
        }

        public Shape mirror(Mirror mirror) {
            if (!corner) {
                return this;
            }
            return switch (mirror) {
                case LEFT_RIGHT -> switch (this) {
                    case CORNER_NORTH -> CORNER_WEST;
                    case CORNER_WEST -> CORNER_NORTH;
                    case CORNER_EAST -> CORNER_SOUTH;
                    case CORNER_SOUTH -> CORNER_EAST;
                    default -> this;
                };
                case FRONT_BACK -> switch (this) {
                    case CORNER_NORTH -> CORNER_EAST;
                    case CORNER_EAST -> CORNER_NORTH;
                    case CORNER_SOUTH -> CORNER_WEST;
                    case CORNER_WEST -> CORNER_SOUTH;
                    default -> this;
                };
                case NONE -> this;
            };
        }
    }
}
