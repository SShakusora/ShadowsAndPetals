package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class RawConcreteBlock extends Block {
    public static final MapCodec<RawConcreteBlock> CODEC = simpleCodec(RawConcreteBlock::new);
    public static final EnumProperty<TextureVariant> TEXTURE = EnumProperty.create("texture", TextureVariant.class);

    public RawConcreteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TEXTURE, TextureVariant.BLANK));
    }

    @Override
    protected MapCodec<RawConcreteBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TEXTURE);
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
