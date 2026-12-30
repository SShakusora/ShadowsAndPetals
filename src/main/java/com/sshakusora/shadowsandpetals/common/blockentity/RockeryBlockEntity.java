package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPart;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/**
 * Stores which part of which rockery a block is, and passes it to the block's model.
 */
public final class RockeryBlockEntity extends BlockEntity {
    public static final ModelProperty<RockeryPart> MODEL_PROPERTY = new ModelProperty<>();
    public static final String SIZE_KEY = "Size";
    private static final String PART_KEY = "Part";

    private RockeryPart part = RockeryPart.DEFAULT;

    public RockeryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROCKERY.get(), pos, state);
    }

    public static ModelData modelData(RockeryPart part) {
        return ModelData.builder().with(MODEL_PROPERTY, part).build();
    }

    public RockeryPart getPart() {
        return part;
    }

    public void setPart(RockeryPart part) {
        this.part = part;
        setChanged();
        updateModel();
    }

    /**
     * Sends the part to clients, or redraws the block on them.
     */
    private void updateModel() {
        requestModelDataUpdate();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        part = new RockeryPart(RockeryDimensions.bySuffix(tag.getString(SIZE_KEY)), tag.getInt(PART_KEY));
        requestModelDataUpdate();
        if (level != null && !level.isClientSide) {
            setChanged();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void writeSafeData(CompoundTag tag) {
        tag.putString(SIZE_KEY, part.dimensions().suffix());
        tag.putInt(PART_KEY, part.index());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        writeSafeData(tag);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        // An item always places a complete structure, whichever part it was copied from.
        tag.remove(PART_KEY);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
                             HolderLookup.Provider registries) {
        super.onDataPacket(connection, packet, registries);
        updateModel();
    }

    @Override
    public ModelData getModelData() {
        return modelData(part);
    }
}
