package com.sshakusora.shadowsandpetals.common.datamap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Objects;
import java.util.Optional;

public record BonsaiTree(Block trunk, Optional<Block> leaves) {
    private static final Codec<Block> NON_AIR_BLOCK_CODEC = BuiltInRegistries.BLOCK.byNameCodec().validate(
            block -> block == Blocks.AIR
                    ? DataResult.error(() -> "Bonsai tree block cannot be minecraft:air")
                    : DataResult.success(block)
    );
    public static final Codec<BonsaiTree> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            NON_AIR_BLOCK_CODEC.fieldOf("trunk").forGetter(BonsaiTree::trunk),
            NON_AIR_BLOCK_CODEC.optionalFieldOf("leaves").forGetter(BonsaiTree::leaves)
    ).apply(instance, BonsaiTree::new));

    public BonsaiTree {
        Objects.requireNonNull(trunk, "trunk");
        Objects.requireNonNull(leaves, "leaves");
        if (trunk == Blocks.AIR) {
            throw new IllegalArgumentException("Bonsai tree trunk cannot be minecraft:air");
        }
        if (leaves.filter(block -> block == Blocks.AIR).isPresent()) {
            throw new IllegalArgumentException("Bonsai tree leaves cannot be minecraft:air");
        }
    }

    public BonsaiTree(Block trunk, Block leaves) {
        this(trunk, Optional.of(leaves));
    }

    public Block leavesOrDefault() {
        return leaves.orElse(Blocks.OAK_LEAVES);
    }
}
