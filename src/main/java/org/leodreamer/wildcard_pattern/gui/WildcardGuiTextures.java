package org.leodreamer.wildcard_pattern.gui;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;

public final class WildcardGuiTextures {
    public static final IGuiTexture BUTTON = ResourceBorderTexture.BUTTON_COMMON;
    public static final IGuiTexture CLOSE_ICON = new TextTexture("×");
    public static final IGuiTexture SLOT = new ResourceTexture("gtceu:textures/gui/base/slot.png");
    public static final ResourceTexture PROGRESS_BAR_ARROW = new ResourceTexture("gtceu:textures/gui/progress_bar/progress_bar_arrow.png");

    private WildcardGuiTextures() {
    }
}
