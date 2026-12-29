package com.sshakusora.shadowsandpetals.common.block.curtain;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * A single-cell curtain using the upper panel of the long curtain.
 */
public class CurtainBlock extends AbstractCurtainBlock {
    public static final MapCodec<CurtainBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(AbstractCurtainBlock::color),
            propertiesCodec()).apply(instance, CurtainBlock::new));

    private static final VoxelShape RAIL_BOX = Block.box(0, 14, 14, 16, 16, 16);
    private static final Map<Direction, VoxelShape> CLOSED_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 0, 13, 16, 16, 16));
    private static final Map<Direction, VoxelShape> OPEN_RIGHT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(0, 0, 12, 4, 16, 17), RAIL_BOX).optimize());
    private static final Map<Direction, VoxelShape> OPEN_LEFT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(12, 0, 12, 16, 16, 17), RAIL_BOX).optimize());

    public CurtainBlock(DyeColor color, Properties properties) {
        super(color, properties);
    }

    @Override
    public Size size() {
        return Size.CURTAIN;
    }

    @Override
    protected MapCodec<? extends CurtainBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(pos).canBeReplaced(context)) {
            return null;
        }
        Direction facing = context.getHorizontalDirection().getOpposite();
        CurtainSide side = CurtainStructure.sideForPlacement(
                level,
                pos,
                facing,
                context.getPlayer() != null && context.getPlayer().isSecondaryUseActive()
        );
        boolean powered = level.hasNeighborSignal(pos);
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(SIDE, side)
                .setValue(POWERED, powered)
                .setValue(OPEN, powered);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(OPEN)) {
            return CLOSED_SHAPES.get(state.getValue(FACING));
        }
        Map<Direction, VoxelShape> shapes = state.getValue(SIDE) == CurtainSide.LEFT
                ? OPEN_LEFT_SHAPES : OPEN_RIGHT_SHAPES;
        return shapes.get(state.getValue(FACING));
    }
}
