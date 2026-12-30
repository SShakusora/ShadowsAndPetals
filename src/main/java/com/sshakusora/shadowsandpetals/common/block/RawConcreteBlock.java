package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class RawConcreteBlock extends Block {
    public static final MapCodec<RawConcreteBlock> CODEC = simpleCodec(RawConcreteBlock::new);
    public static final EnumProperty<TextureVariant> TEXTURE = EnumProperty.create("texture", TextureVariant.class);

    public RawConcreteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TEXTURE, TextureVariant.BLANK));
    }

    public static void playCycleSound(Level level, BlockPos pos, TextureVariant variant) {
        level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7F,
                0.75F + variant.ordinal() * 0.1F);
    }

    private static void cycleTexture(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState cycled = state.cycle(TEXTURE);
        if (level.setBlock(pos, cycled, Block.UPDATE_CLIENTS)) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, cycled));
            playCycleSound(level, pos, cycled.getValue(TEXTURE));
        }
    }

    @Override
    protected MapCodec<RawConcreteBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TEXTURE);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (hand != InteractionHand.MAIN_HAND || !stack.is(ModItems.HAMMER)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            cycleTexture(level, pos, state, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    public enum TextureVariant implements StringRepresentable {
        BLANK("blank"),
        SINGLE_HOLE("single_hole"),
        FOUR_HOLE("four_hole");

        private final String serializedName;

        TextureVariant(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }
}
