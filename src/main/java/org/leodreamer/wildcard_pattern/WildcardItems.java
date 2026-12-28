package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.common.data.GTItems;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import org.leodreamer.wildcard_pattern.gui.WildcardPatternItem;

public class WildcardItems {
    public static final ItemEntry<WildcardPatternItem> WILDCARD_PATTERN = ((ItemBuilder)WildcardPattern.REGISTRATE
            .item("wildcard_pattern", WildcardPatternItem::new)
            .lang("Wildcard Pattern")
            .model(NonNullBiConsumer.noop())
            .properties(p -> p.stacksTo(1))
            .onRegister(GTItems.attach(new WildcardPatternBehavior())))
        .register();

    public static void init() {
    }
}
