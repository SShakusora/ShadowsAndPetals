package com.sshakusora.shadowsandpetals.client.creativetab;

import com.sshakusora.shadowsandpetals.common.creativetab.CreativeTabSection;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * State belongs to a menu instance; snapshots detect same-size content replacements as well as reloads.
 */
public final class CreativeTabMenuState {
    private final Map<ResourceLocation, BannerAnimation> animations = new HashMap<>();
    private @Nullable ResourceLocation tabId;
    private long revision = -1;
    private List<ItemStack> snapshot = List.of();
    private List<ItemStack> sourceSnapshot = List.of();
    private CreativeTabLayout<ItemStack, CreativeTabSection> layout = new CreativeTabLayout<>(List.of(), List.of());
    private int scrollRow;

    private static boolean matches(List<ItemStack> first, List<ItemStack> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int index = 0; index < first.size(); index++) {
            if (!ItemStack.matches(first.get(index), second.get(index))) {
                return false;
            }
        }
        return true;
    }

    public void prepare(CreativeModeTab tab, List<ItemStack> items) {
        ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        CreativeTabSections sections = CreativeTabSections.INSTANCE;
        if (tab.getType() != CreativeModeTab.Type.CATEGORY || tab.hasSearchBar() || !sections.supports(id)) {
            // A resource pack may remove support while this menu is open.
            if (id.equals(tabId) && matches(items, snapshot)) {
                items.clear();
                items.addAll(sourceSnapshot.stream().map(ItemStack::copy).toList());
            }
            tabId = null;
            revision = sections.revision();
            snapshot = List.of();
            sourceSnapshot = List.of();
            layout = new CreativeTabLayout<>(List.of(), List.of());
            animations.clear();
            return;
        }
        boolean unchanged = id.equals(tabId) && matches(items, snapshot);
        if (unchanged && revision == sections.revision()) {
            return;
        }

        List<CreativeTabSection> ordered = new ArrayList<>(sections.forTab(id));
        CreativeTabSection fallback = CreativeTabSection.fallback(id);
        ordered.add(fallback);
        Map<ResourceLocation, CreativeTabSection> byItem = new HashMap<>();
        ordered.forEach(section -> section.items().forEach(item -> byItem.putIfAbsent(item, section)));
        List<ItemStack> source = unchanged ? sourceSnapshot : items.stream().filter(stack -> !stack.isEmpty()).toList();
        sourceSnapshot = source.stream().map(ItemStack::copy).toList();
        layout = CreativeTabLayout.arrange(source, ordered,
                stack -> byItem.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()), fallback), ItemStack.EMPTY);
        items.clear();
        items.addAll(layout.items());
        snapshot = items.stream().map(ItemStack::copy).toList();
        tabId = id;
        revision = sections.revision();
        animations.clear();
    }

    public CreativeTabLayout<ItemStack, CreativeTabSection> layout() {
        return layout;
    }

    public boolean needsReload() {
        return revision != CreativeTabSections.INSTANCE.revision();
    }

    public int scrollRow() {
        return scrollRow;
    }

    public boolean hasPinnedBanner() {
        return layout.pinnedBanner(scrollRow).isPresent();
    }

    public void setScrollRow(int scrollRow) {
        this.scrollRow = scrollRow;
    }

    public BannerAnimation animation(CreativeTabSection section) {
        return animations.computeIfAbsent(section.id(), id -> new BannerAnimation());
    }
}
