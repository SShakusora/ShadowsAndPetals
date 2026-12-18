package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.BoxBlock;
import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

/**
 * Stores the item represented by a box. A half box keeps its content in {@code Content}; a
 * full box additionally stores the upper half in {@code TopContent}. A missing content value
 * means the box is empty.
 */
public class BoxBlockEntity extends BlockEntity {
    /**
     * Client model data key. The value is an immutable snapshot of the resolved content ids,
     * which keeps the chunk compiler off the live block entity state.
     */
    public static final ModelProperty<RenderData> RENDER_DATA = new ModelProperty<>();

    /**
     * Resolved content snapshot consumed by the baked block model. Both ids are already
     * validated against the item registry and never point at air; {@code null} means that
     * half of the box is empty. {@code content} is the lower half (or the only half of a
     * single box), {@code topContent} is only present on a full box's upper half.
     */
    public record RenderData(@Nullable ResourceLocation content, @Nullable ResourceLocation topContent) {
    }

    private static final RenderData EMPTY_RENDER_DATA = new RenderData(null, null);

    @Nullable
    private String contentRaw;
    @Nullable
    private String topContentRaw;
    private boolean primaryIsTop;
    private RenderData renderData = EMPTY_RENDER_DATA;

    /**
     * Set while an existing half is being turned into a full box. During that window the
     * vanilla block item merges the incoming stack data into this entity before applying
     * implicit components, so the old half's data must not be overwritten.
     */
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
    @Deprecated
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
        // The slab type decides which half the stored contents belong to, so the snapshot may
        // need to be re-published even though the raw ids themselves did not change.
        this.refreshRenderData();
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
        this.refreshRenderData();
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
        if (this.contentRaw != null) {
            tag.putString(BoxContents.CONTENT_TAG, this.contentRaw);
            hasData = true;
        }
        if (type == SlabType.DOUBLE) {
            // Always present so a full box item stays full even when a half is empty.
            tag.putString(BoxContents.TOP_CONTENT_TAG,
                    this.topContentRaw != null ? this.topContentRaw : BoxContents.EMPTY_CONTENT_ID);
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
        boolean hasTopTag = tag != null && tag.contains(BoxContents.TOP_CONTENT_TAG, Tag.TAG_STRING);

        if (this.mergePending && !hasTopTag) {
            String incoming = contentTag(tag);
            if (this.primaryIsTop) {
                this.topContentRaw = this.contentRaw;
                this.contentRaw = incoming;
            } else {
                this.topContentRaw = incoming;
            }
            this.primaryIsTop = false;
            this.mergePending = false;
            this.refreshRenderData();
            this.setChanged();
            return;
        }

        if (type == SlabType.DOUBLE) {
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
        this.refreshRenderData();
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

    @Override
    public ModelData getModelData() {
        return ModelData.of(RENDER_DATA, this.renderData);
    }

    /**
     * Re-resolves the stored raw ids into an immutable snapshot and publishes it. The raw
     * strings are the source of truth, so the snapshot always contains only registered,
     * non-air item ids; unknown or malformed values become {@code null}. The model data cache
     * is refreshed unconditionally so even an empty box exposes a (null, null) snapshot, while
     * the chunk section is only re-meshed when the snapshot actually changed.
     */
    private void refreshRenderData() {
        RenderData next = new RenderData(
                resolveContentId(this.contentRaw),
                resolveContentId(this.topContentRaw));
        boolean changed = !next.equals(this.renderData);
        this.renderData = next;

        // Refreshes the per-section ModelData cache on the client; a no-op on a server level.
        this.requestModelDataUpdate();
        if (changed) {
            this.markClientSectionDirty();
        }
    }

    /**
     * Schedules a chunk section rebuild on the client. {@code requestModelDataUpdate} only
     * invalidates the ModelData cache, and {@code ClientLevel.sendBlockUpdated} merely dirties
     * the renderer without emitting a packet, so this is the client-side path that makes the
     * new quads appear. Both no-op when this entity is not attached to a client level.
     */
    private void markClientSectionDirty() {
        if (this.level == null || !this.level.isClientSide) {
            return;
        }

        BlockState state = this.getBlockState();
        this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Nullable
    private static ResourceLocation resolveContentId(@Nullable String rawContent) {
        if (rawContent == null) {
            return null;
        }

        ResourceLocation contentId = ResourceLocation.tryParse(rawContent);
        if (contentId == null) {
            return null;
        }

        Item item = BuiltInRegistries.ITEM.getOptional(contentId).orElse(Items.AIR);
        return item == Items.AIR ? null : BuiltInRegistries.ITEM.getKey(item);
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
