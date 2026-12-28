package org.leodreamer.wildcard_pattern.gui;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.network.chat.Component;

public interface WildcardEditorPage {
    Widget createMainPage(WildcardEditorWidget editor);

    IGuiTexture getTabIcon();

    Component getTitle();
}
