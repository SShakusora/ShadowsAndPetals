package com.sshakusora.shadowsandpetals.compat.create;

import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.sshakusora.shadowsandpetals.common.block.RawConcreteBlock;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPart;
import com.sshakusora.shadowsandpetals.common.blockentity.RockeryBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class CreateCompat {
    private CreateCompat() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(CreateCompat::onCommonSetup);
        NeoForge.EVENT_BUS.addListener(CreateCompat::onRightClickBlock);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        SchematicRequirementRegistries.BLOCKS.register(
                ModBlocks.ROCKERY.get(),
                (state, be) -> new ItemRequirement(ItemRequirement.ItemUseType.CONSUME, Items.STONE)
        );
        SafeNbtWriterRegistry.REGISTRY.register(
                ModBlockEntities.ROCKERY.get(),
                (be, tag, registries) -> {
                    if (be instanceof RockeryBlockEntity rockery) {
                        rockery.writeSafeData(tag);
                    }
                }
        );
        MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS.register(
                ModBlockEntities.ROCKERY.get(),
                CreateCompat::transformRockery
        );
    }

    private static void transformRockery(BlockEntity blockEntity, StructureTransform transform) {
        if (!(blockEntity instanceof RockeryBlockEntity rockery)
                || transform.mirror == null
                || transform.mirror == Mirror.NONE) {
            return;
        }
        RockeryPart part = rockery.getPart();
        RockeryDimensions dimensions = part.dimensions();
        if (dimensions.width() <= 1) {
            return;
        }
        Vec3i local = dimensions.localPos(part.index());
        int mirroredX = dimensions.width() - 1 - local.getX();
        int mirroredIndex = (mirroredX * dimensions.height() + local.getY()) * dimensions.depth() + local.getZ();
        rockery.setPart(new RockeryPart(dimensions, mirroredIndex));
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().is(ModItems.HAMMER)
                || event.getUseBlock() == TriState.FALSE) {
            return;
        }
        Player player = event.getEntity();
        if (player.isSpectator() || player.isSecondaryUseActive()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat)) {
            return;
        }
        BlockState material = copycat.getMaterial();
        if (!(material.getBlock() instanceof RawConcreteBlock)) {
            return;
        }
        if (!level.isClientSide) {
            BlockState cycled = material.cycle(RawConcreteBlock.TEXTURE);
            copycat.setMaterial(cycled);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, level.getBlockState(pos)));
            RawConcreteBlock.playCycleSound(level, pos, cycled.getValue(RawConcreteBlock.TEXTURE));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
}
