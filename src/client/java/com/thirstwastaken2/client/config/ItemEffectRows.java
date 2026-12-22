package com.thirstwastaken2.client.config;

import com.thirstwastaken2.client.platform.ClientVanilla;
import com.thirstwastaken2.config.SicknessEffect;
import com.thirstwastaken2.config.ThirstConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The Effects tab of the Item Values page: the config's {@code itemEffects}. A row that adds an item, then
 * for each item a heading with its name and a button that takes it off, over the same effect rows the
 * sickness tables use ({@link SicknessRows#addLines}). The mod lists nothing here, so nothing has a
 * default to go back to. Items of mods that are not installed are hidden and stay in the file.
 *
 * <p>Like the sickness tables, every edit swaps {@code itemEffects} whole, since in singleplayer the
 * server reads the same config from its own thread.
 */
final class ItemEffectRows {
    private static final String PREFIX = "thirstwastaken2.config.";

    private ItemEffectRows() { }

    static void addPage(List<ConfigRow> rows, Runnable refresh) {
        rows.add(ItemValueRows.addRow(PREFIX + "item_effects.add.tooltip",
                id -> ThirstConfig.get().itemEffects.containsKey(id),
                id -> setLines(id.toString(), List.of()), refresh));
        int hidden = 0;
        for (String id : listedIds()) {
            if (ItemValueRows.installed(id) == null) hidden++;
            else addItem(rows, id, refresh);
        }
        if (listedIds().isEmpty()) rows.add(ConfigRow.note(Component.translatable(PREFIX + "item_effects.empty")));
        if (hidden > 0) rows.add(ConfigRow.note(Component.translatable(PREFIX + "item_values.hidden", hidden)));
    }

    /** Adds the items whose id or name contains {@code query}, already lower case, with their effects. Returns how many. */
    static int addMatching(List<ConfigRow> rows, String query, Runnable refresh) {
        int count = 0;
        for (String id : listedIds()) {
            Item item = ItemValueRows.installed(id);
            if (item == null) continue;
            if (!id.contains(query) && !ItemValueRows.name(item).getString().toLowerCase(Locale.ROOT).contains(query)) continue;
            addItem(rows, id, refresh);
            count++;
        }
        return count;
    }

    /** Whether the tab shows any item. Ids of mods that are not installed do not count. */
    static boolean anyChanged() {
        for (String id : ThirstConfig.get().itemEffects.keySet()) {
            if (ItemValueRows.installed(id) != null) return true;
        }
        return false;
    }

    /** Takes off every item the tab shows. Ids of mods that are not installed stay in the file. */
    static void resetAll() {
        for (String id : listedIds()) {
            if (ItemValueRows.installed(id) != null) remove(id);
        }
    }

    private static void addItem(List<ConfigRow> rows, String id, Runnable refresh) {
        ConfigRow heading = itemRow(id, ItemValueRows.installed(id), refresh);
        rows.add(heading);
        SicknessRows.addLines(rows, heading, new SicknessRows.Lines() {
            @Override
            public List<SicknessEffect> get() {
                return ThirstConfig.get().itemEffects.getOrDefault(id, List.of());
            }

            @Override
            public void set(List<SicknessEffect> lines) {
                setLines(id, lines);
            }
        }, PREFIX + "item_effects.add_effect.tooltip", refresh);
    }

    /** An item's heading: its icon and name, the names of the effect rows' columns, and the button that takes it off. */
    private static ConfigRow itemRow(String id, Item item, Runnable refresh) {
        Component name = ItemValueRows.name(item);
        ItemStack[] icon = new ItemStack[1];
        AbstractWidget background = ClientVanilla.canvas(0, ConfigRow.OPTION_HEIGHT, name, (graphics, widget, mouseX, mouseY) -> {
            int x = widget.getX();
            int y = widget.getY();
            int height = widget.getHeight();
            graphics.fill(x, y, x + widget.getWidth(), y + height, ConfigTheme.BAND);
            int[] columns = SicknessRows.columnsFrom(x + widget.getWidth() + ConfigRow.GAP + ConfigRow.RESET_WIDTH);
            int textX = x + ConfigRow.PADDING;
            // Mod Menu can open the screen from the title screen, where a stack cannot be built yet.
            if (Minecraft.getInstance().level != null) {
                if (icon[0] == null) icon[0] = new ItemStack(item);
                ConfigTheme.item(graphics, icon[0], textX, y + (height - 16) / 2);
                textX += 20;
            }
            int textY = y + (height - 8) / 2;
            ConfigTheme.clippedText(graphics, ConfigRow.font(), name, textX, textY,
                    columns[0] - ConfigRow.GAP - textX, ConfigTheme.TEXT);
            SicknessRows.paintColumnNames(graphics, columns, textY);
        });
        background.setTooltip(Tooltip.create(SicknessRows.columnLegend(Component.literal(id))));

        Component removeLabel = Component.translatable(PREFIX + "item_effects.remove");
        AbstractWidget remove = ClientVanilla.button(ConfigRow.RESET_WIDTH, ConfigRow.CONTROL_HEIGHT, removeLabel, () -> {
            remove(id);
            refresh.run();
        }, (graphics, widget, mouseX, mouseY) -> ConfigRow.paintIconButton(graphics, widget,
                SicknessRows.REMOVE_ICON, SicknessRows.REMOVE));
        remove.setTooltip(Tooltip.create(removeLabel));

        return new ConfigRow(List.of(background, remove)) {
            @Override
            int height(int width) {
                return ConfigRow.OPTION_HEIGHT;
            }

            @Override
            void place(int x, int y, int width) {
                int removeX = x + width - ConfigRow.RESET_WIDTH;
                background.setPosition(x, y);
                background.setWidth(removeX - ConfigRow.GAP - x);
                remove.setPosition(removeX, y + 1);
            }
        };
    }

    private static Set<String> listedIds() {
        return new TreeSet<>(ThirstConfig.get().itemEffects.keySet());
    }

    private static void setLines(String id, List<SicknessEffect> lines) {
        ThirstConfig config = ThirstConfig.get();
        Map<String, List<SicknessEffect>> next = new LinkedHashMap<>(config.itemEffects);
        next.put(id, new ArrayList<>(lines));
        config.itemEffects = next;
    }

    private static void remove(String id) {
        ThirstConfig config = ThirstConfig.get();
        Map<String, List<SicknessEffect>> next = new LinkedHashMap<>(config.itemEffects);
        next.remove(id);
        config.itemEffects = next;
    }
}
