package com.sshakusora.shadowsandpetals.client.creativetab;

import java.util.*;
import java.util.function.Function;

/**
 * Pure grid layout: placeholders exist only in the client menu, never in tab registration.
 */
public record CreativeTabLayout<T, S>(List<T> items, List<Banner<S>> banners) {
    public static final int COLUMNS = 9;
    public static final int VISIBLE_ROWS = 5;
    public static final int ROW_HEIGHT = 18;

    public CreativeTabLayout {
        items = List.copyOf(items);
        banners = List.copyOf(banners);
    }

    public static <T, S> CreativeTabLayout<T, S> arrange(List<T> source, List<S> sections,
                                                         Function<T, S> sectionOf, T empty) {
        Map<S, List<T>> groups = new LinkedHashMap<>();
        sections.forEach(section -> groups.put(section, new ArrayList<>()));
        for (T item : source) {
            groups.computeIfAbsent(sectionOf.apply(item), section -> new ArrayList<>()).add(item);
        }

        List<T> items = new ArrayList<>();
        List<Banner<S>> banners = new ArrayList<>();
        for (Map.Entry<S, List<T>> group : groups.entrySet()) {
            if (group.getValue().isEmpty()) {
                continue;
            }
            while (items.size() % COLUMNS != 0) {
                items.add(empty);
            }
            banners.add(new Banner<>(group.getKey(), items.size() / COLUMNS));
            for (int column = 0; column < COLUMNS; column++) {
                items.add(empty);
            }
            items.addAll(group.getValue());
        }
        return new CreativeTabLayout<>(items, banners);
    }

    /**
     * The last section at the viewport top owns the sticky row until the next banner reaches it.
     */
    public Optional<Banner<S>> pinnedBanner(int scrollRow) {
        Banner<S> current = null;
        for (Banner<S> banner : banners) {
            if (banner.row() > scrollRow) {
                break;
            }
            current = banner;
        }
        return current != null && current.row() < scrollRow
                ? Optional.of(current) : Optional.empty();
    }

    public int displayRow(Banner<S> banner, int scrollRow) {
        return pinnedBanner(scrollRow).filter(banner::equals).isPresent() ? 0 : banner.visibleRow(scrollRow);
    }

    public record Banner<S>(S section, int row) {
        public int visibleRow(int scrollRow) {
            return row - scrollRow;
        }

        public boolean isVisible(int scrollRow) {
            return visibleRow(scrollRow) >= 0 && visibleRow(scrollRow) < VISIBLE_ROWS;
        }
    }
}
