package org.leodreamer.wildcard_pattern.gui;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.TabButton;
import com.lowdragmc.lowdraglib.gui.widget.TabContainer;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.math.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.leodreamer.wildcard_pattern.WildcardItems;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardFilterFancyConfigurator;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardIOFancyConfigurator;
import org.leodreamer.wildcard_pattern.wildcard.gui.WildcardIndexPage;

public final class WildcardEditorWidget extends WidgetGroup {
    private final WildcardUIFactory.Holder holder;

    public WildcardEditorWidget(WildcardPatternLogic logic, Player player, WildcardUIFactory.Holder holder) {
        super(0, 0, 198, 234);
        this.holder = holder;
        this.addWidget(new LabelWidget(9, 5, Component.translatable("sftcore.item.wildcard_pattern.config").getString()));
        TabContainer tabs = new TabContainer(8, 20, 182, 128);
        WildcardIndexPage preview = new WildcardIndexPage(holder::currentStack, player.level(), 0, 0, 158, 80);
        WildcardIOFancyConfigurator input = new WildcardIOFancyConfigurator(logic, WildcardPatternLogic.IO.IN, stack -> holder.markAsDirty());
        WildcardIOFancyConfigurator output = new WildcardIOFancyConfigurator(logic, WildcardPatternLogic.IO.OUT, stack -> holder.markAsDirty());
        WildcardFilterFancyConfigurator filter = new WildcardFilterFancyConfigurator(logic, stack -> holder.markAsDirty());
        this.addTab(tabs, 0, new ItemStackTexture(new Item[]{(Item)WildcardItems.WILDCARD_PATTERN.get()}), preview, "preview");
        this.addTab(tabs, 1, input.getTabIcon(), (WidgetGroup)input.createMainPage(this), "input");
        this.addTab(tabs, 2, output.getTabIcon(), (WidgetGroup)output.createMainPage(this), "output");
        this.addTab(tabs, 3, filter.getTabIcon(), (WidgetGroup)filter.createMainPage(this), "filter");
        this.addWidget(tabs);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addWidget(
                    new SlotWidget(player.getInventory(), 9 + row * 9 + column, 18 + 18 * column, 154 + 18 * row, true, true)
                        .setBackground(new IGuiTexture[]{WildcardGuiTextures.SLOT})
                );
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addWidget(
                new SlotWidget(player.getInventory(), column, 18 + 18 * column, 212, true, true).setBackground(new IGuiTexture[]{WildcardGuiTextures.SLOT})
            );
        }
    }

    public boolean isValidEditingItem() {
        return !this.holder.isInvalid();
    }

    private void addTab(TabContainer tabs, int index, IGuiTexture icon, WidgetGroup contents, String name) {
        contents.setSelfPosition(Position.of(22, 0));
        contents.setId("wildcard_" + name);
        TabButton button = new TabButton(0, index * 25, 20, 23)
            .setBaseTexture(new IGuiTexture[]{ResourceBorderTexture.BUTTON_COMMON, icon})
            .setPressedTexture(new IGuiTexture[]{ResourceBorderTexture.BUTTON_COMMON.copy().setColor(-8339457), icon});
        button.setId("wildcard_tab_" + name);
        tabs.addTab(button, contents);
    }
}
