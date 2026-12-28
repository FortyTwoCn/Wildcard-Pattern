package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.lowdragmc.lowdraglib.gui.factory.UIFactory;
import com.tterrag.registrate.providers.ProviderType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.leodreamer.wildcard_pattern.gui.WildcardUIFactory;
import org.leodreamer.wildcard_pattern.lang.WildcardLangHandler;

@Mod("wildcard_pattern")
public class WildcardPattern {
    public static final String MOD_ID = "wildcard_pattern";
    public static final GTRegistrate REGISTRATE = GTRegistrate.create("wildcard_pattern");

    public WildcardPattern(IEventBus bus) {
        REGISTRATE.registerEventListeners(bus);
        WildcardCreativeTab.init();
        WildcardItems.init();
        REGISTRATE.addDataGenerator(ProviderType.LANG, WildcardLangHandler::init);
        UIFactory.register(WildcardUIFactory.INSTANCE);
    }
}
