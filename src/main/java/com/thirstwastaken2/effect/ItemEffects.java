package com.thirstwastaken2.effect;

import com.thirstwastaken2.config.SicknessEffect;
import com.thirstwastaken2.config.ThirstConfig;
import com.thirstwastaken2.platform.Vanilla;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * The effects the config's {@code itemEffects} give for eating or drinking an item, rolled like bad
 * water's. The list is empty by default. It is keyed by item alone, so {@code minecraft:potion} covers
 * every potion as well as a water bottle.
 */
public final class ItemEffects {
    private ItemEffects() { }

    /** Rolls the effects listed for {@code item}. Server only; asked once per item eaten or drunk. */
    public static void give(Player player, Item item) {
        ThirstConfig config = ThirstConfig.get();
        if (config.itemEffects.isEmpty() || !(player instanceof ServerPlayer)) return;
        List<SicknessEffect> lines = config.itemEffects.get(Vanilla.itemId(item).toString());
        if (lines != null) WaterSickness.rollLines(player, lines, player.getRandom()::nextFloat);
    }
}
