package org.leodreamer.wildcard_pattern.wildcard.gui;

import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.leodreamer.wildcard_pattern.gui.WildcardEditorPage;
import org.leodreamer.wildcard_pattern.gui.WildcardEditorWidget;
import org.leodreamer.wildcard_pattern.gui.WildcardGuiTextures;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardComponentUI;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

@DataGenScanned
public class WildcardIOFancyConfigurator implements WildcardEditorPage {
    private final WildcardPatternLogic logic;
    private final WildcardPatternLogic.IO io;
    private final Consumer<ItemStack> onSave;
    private WildcardComponentListGroup<IWildcardIOComponent> componentList;
    private WildcardEditorWidget editor;
    @RegisterLanguage("Input Configuration")
    private static final String TITLE_IN = "sftcore.item.wildcard_pattern.io.title_in";
    @RegisterLanguage("Output Configuration")
    private static final String TITLE_OUT = "sftcore.item.wildcard_pattern.io.title_out";
    @RegisterLanguage("Save")
    private static final String SAVE = "sftcore.item.wildcard_pattern.io.save";
    @RegisterLanguage("Single")
    private static final String CREATE_SINGLE = "sftcore.item.wildcard_pattern.io.single";
    @RegisterLanguage("Tag")
    private static final String CREATE_TAG = "sftcore.item.wildcard_pattern.io.tag";
    @RegisterLanguage("Create an ingredient with a fixed item")
    private static final String CREATE_SINGLE_TOOLTIP = "sftcore.item.wildcard_pattern.io.single.tooltip";
    @RegisterLanguage("Create an ingredient with the GT tag")
    private static final String CREATE_TAG_TOOLTIP = "sftcore.item.wildcard_pattern.io.tag.tooltip";
    @RegisterLanguage("Delete this ingredient")
    private static final String DELETE_TOOLTIP = "sftcore.item.wildcard_pattern.io.delete.tooltip";

    public WildcardIOFancyConfigurator(WildcardPatternLogic logic, WildcardPatternLogic.IO io, Consumer<ItemStack> onSave) {
        this.logic = logic;
        this.io = io;
        this.onSave = onSave;
    }

    @Override
    public Widget createMainPage(WildcardEditorWidget ui) {
        this.editor = ui;
        WidgetGroup global = new WidgetGroup(0, 0, 158, 128);
        this.componentList = new WildcardComponentListGroup<>(this.logic.getIOComponents(this.io), 0, 0, 158);
        this.componentList
            .setLineStyle(
                (i, group) -> group.addWidget(
                        new ButtonWidget(138, 5, 14, 14, cd -> this.componentList.removeComponent(i))
                            .setBackground(new IGuiTexture[]{WildcardGuiTextures.BUTTON, WildcardGuiTextures.CLOSE_ICON})
                            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.io.delete.tooltip")})
                    )
            );
        ButtonWidget saveBtn = this.createBottomBtn(Component.translatable("sftcore.item.wildcard_pattern.io.save"), 126, cd -> this.save());
        saveBtn.setId("wildcard_save_" + this.io.name().toLowerCase(Locale.ROOT));
        Widget createSimple = this.createBottomBtn(
                Component.translatable("sftcore.item.wildcard_pattern.io.single"), 2, cd -> this.componentList.addComponent(SimpleIOComponent.empty())
            )
            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.io.single.tooltip")});
        createSimple.setId("wildcard_add_simple_" + this.io.name().toLowerCase(Locale.ROOT));
        Widget createTagPrefix = this.createBottomBtn(
                Component.translatable("sftcore.item.wildcard_pattern.io.tag"), 37, cd -> this.componentList.addComponent(TagIOComponent.empty())
            )
            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.io.tag.tooltip")});
        createTagPrefix.setId("wildcard_add_tag_" + this.io.name().toLowerCase(Locale.ROOT));
        DraggableScrollableWidgetGroup scroll = new DraggableScrollableWidgetGroup(0, 0, 158, 104).setDraggable(false).setScrollable(true).setUseScissor(true);
        scroll.setId("wildcard_scroll_" + this.io.name().toLowerCase(Locale.ROOT));
        scroll.addWidget(this.componentList);
        global.addWidget(scroll);
        global.addWidget(saveBtn);
        global.addWidget(createSimple);
        global.addWidget(createTagPrefix);
        return global;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new TextTexture(this.io.name());
    }

    @Override
    public Component getTitle() {
        return Component.translatable(
            this.io == WildcardPatternLogic.IO.IN ? "sftcore.item.wildcard_pattern.io.title_in" : "sftcore.item.wildcard_pattern.io.title_out"
        );
    }

    private ButtonWidget createBottomBtn(Component label, int x, Consumer<ClickData> onPressed) {
        return new ButtonWidget(
            x, 108, 30, 20, new GuiTextureGroup(new IGuiTexture[]{ResourceBorderTexture.BUTTON_COMMON.copy(), new TextTexture(label.getString())}), onPressed
        );
    }

    private void save() {
        if (this.editor.isValidEditingItem()) {
            ArrayList<IWildcardIOComponent> components = this.componentList.getComponents();
            components.forEach(IWildcardComponentUI::onSave);
            ItemStack stack = this.logic.setIOComponents(this.io, components);
            this.onSave.accept(stack);
        }
    }
}
