package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.box.BoxBlock;
import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.Nullable;

public class BoxBlockEntity extends BlockEntity {
    @Nullable
    private String contentRaw;
    @Nullable
    private String topContentRaw;
    private boolean primaryIsTop;
    private boolean mergePending;

    public BoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOX.get(), pos, state);
    }

    public ItemStack contentStack() {
        return BoxContents.resolveContent(this.contentRaw);
    }

    public ItemStack topContentStack() {
        return BoxContents.resolveContent(this.topContentRaw);
    }

    @Override
    public void setBlockState(BlockState state) {
        BlockState previous = this.getBlockState();
        if (previous.hasProperty(BoxBlock.TYPE) && state.hasProperty(BoxBlock.TYPE)) {
            SlabType previousType = previous.getValue(BoxBlock.TYPE);
            if (previousType != SlabType.DOUBLE && state.getValue(BoxBlock.TYPE) == SlabType.DOUBLE) {
                this.mergePending = true;
                this.primaryIsTop = previousType == SlabType.TOP;
            }
        }

        super.setBlockState(state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (this.mergePending && !tag.contains(BoxContents.TOP_CONTENT_TAG, Tag.TAG_STRING)) {
            // The incoming stack's component is read in applyImplicitComponents; keep the
            // existing half intact because the item tag was merged on top of its data.
            return;
        }

        this.mergePending = false;
        this.contentRaw = tag.contains(BoxContents.CONTENT_TAG, Tag.TAG_STRING)
                ? tag.getString(BoxContents.CONTENT_TAG)
                : null;
        this.topContentRaw = tag.contains(BoxContents.TOP_CONTENT_TAG, Tag.TAG_STRING)
                ? tag.getString(BoxContents.TOP_CONTENT_TAG)
                : null;
        this.primaryIsTop = tag.getBoolean(BoxContents.PRIMARY_IS_TOP_TAG);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.mergePending) {
            // Serialize the pre-merge half so the incoming tag merge cannot clobber its data.
            if (this.contentRaw != null) {
                tag.putString(BoxContents.CONTENT_TAG, this.contentRaw);
            }
            if (this.primaryIsTop) {
                tag.putBoolean(BoxContents.PRIMARY_IS_TOP_TAG, true);
            }
            return;
        }

        if (this.contentRaw != null) {
            tag.putString(BoxContents.CONTENT_TAG, this.contentRaw);
        }
        if (this.isDoubleState()) {
            tag.putString(BoxContents.TOP_CONTENT_TAG,
                    this.topContentRaw != null ? this.topContentRaw : BoxContents.EMPTY_CONTENT_ID);
        } else if (this.topContentRaw != null) {
            tag.putString(BoxContents.TOP_CONTENT_TAG, this.topContentRaw);
        }
        if (this.primaryIsTop) {
            tag.putBoolean(BoxContents.PRIMARY_IS_TOP_TAG, true);
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        SlabType type = this.slabType();
        if (type == null) {
            return;
        }

        CompoundTag tag = new CompoundTag();
        boolean hasData = false;
        if (type == SlabType.DOUBLE) {
            if (this.contentRaw != null) {
                tag.putString(BoxContents.CONTENT_TAG, this.contentRaw);
            }
            tag.putString(BoxContents.TOP_CONTENT_TAG,
                    this.topContentRaw != null ? this.topContentRaw : BoxContents.EMPTY_CONTENT_ID);
            tag.putBoolean(BoxContents.DOUBLE_BOX_TAG, true);
            hasData = true;
        } else if (this.contentRaw != null) {
            tag.putString(BoxContents.CONTENT_TAG, this.contentRaw);
            hasData = true;
        }

        if (!hasData) {
            return;
        }

        addEntityType(tag, this.getType());
        builder.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        CustomData data = input.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data != null ? data.copyTag() : null;
        SlabType type = this.slabType();
        if (this.mergePending) {
            String incoming = contentTag(tag);
            if (this.primaryIsTop) {
                this.topContentRaw = this.contentRaw;
                this.contentRaw = incoming;
            } else {
                this.topContentRaw = incoming;
            }
            this.primaryIsTop = false;
        } else if (type == SlabType.DOUBLE) {
            this.contentRaw = contentTag(tag);
            this.topContentRaw = tag != null && tag.contains(BoxContents.TOP_CONTENT_TAG, Tag.TAG_STRING)
                    ? tag.getString(BoxContents.TOP_CONTENT_TAG)
                    : null;
            this.primaryIsTop = false;
        } else if (type != null) {
            this.contentRaw = contentTag(tag);
            this.topContentRaw = null;
            this.primaryIsTop = type == SlabType.TOP;
        }

        this.mergePending = false;
        this.setChanged();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }


    @Nullable
    private SlabType slabType() {
        BlockState state = this.getBlockState();
        return state.hasProperty(BoxBlock.TYPE) ? state.getValue(BoxBlock.TYPE) : null;
    }

    private boolean isDoubleState() {
        return this.slabType() == SlabType.DOUBLE;
    }

    @Nullable
    private static String contentTag(@Nullable CompoundTag tag) {
        return tag != null && tag.contains(BoxContents.CONTENT_TAG, Tag.TAG_STRING)
                ? tag.getString(BoxContents.CONTENT_TAG)
                : null;
    }
}
