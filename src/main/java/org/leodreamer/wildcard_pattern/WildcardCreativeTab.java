package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs.RegistrateDisplayItemsGenerator;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;

@DataGenScanned
public class WildcardCreativeTab {
    @RegisterLanguage("Wildcard Pattern")
    private static final String NAME = "sftcore.creative_tab";
    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> WILDCARD_TAB = WildcardPattern.REGISTRATE
        .defaultCreativeTab(
            "wildcard_pattern",
            builder -> builder.displayItems(new RegistrateDisplayItemsGenerator("wildcard_pattern", WildcardPattern.REGISTRATE))
                    .title(Component.translatable("sftcore.creative_tab"))
                    .icon(WildcardItems.WILDCARD_PATTERN::asStack)
                    .build()
        )
        .register();

    public static void init() {
        WildcardPattern.REGISTRATE.defaultCreativeTab((ResourceKey)null);
        WildcardPattern.REGISTRATE.creativeModeTab(() -> WILDCARD_TAB);
    }
}
