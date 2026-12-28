package org.leodreamer.wildcard_pattern.wildcard.gui;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.lowdragmc.lowdraglib.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import java.util.ArrayList;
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
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.FlagFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.PropertyFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleFilterComponent;

@DataGenScanned
public class WildcardFilterFancyConfigurator implements WildcardEditorPage {
    private final WildcardPatternLogic logic;
    private final Consumer<ItemStack> onSave;
    private WildcardComponentListGroup<IWildcardFilterComponent> componentList;
    private WildcardEditorWidget editor;
    @RegisterLanguage("Material Filter Configuration")
    private static final String TITLE = "sftcore.item.wildcard_pattern.filter.title";
    @RegisterLanguage("Save")
    private static final String SAVE = "sftcore.item.wildcard_pattern.filter.save";
    @RegisterLanguage("Single")
    private static final String CREATE_SINGLE = "sftcore.item.wildcard_pattern.filter.single";
    @RegisterLanguage("Create a filter of a fixed material")
    private static final String CREATE_SINGLE_TOOLTIP = "sftcore.item.wildcard_pattern.filter.single.tooltip";
    @RegisterLanguage("Prop")
    private static final String CREATE_PROPERTY = "sftcore.item.wildcard_pattern.filter.property";
    @RegisterLanguage("Create a filter of materials with the given property")
    private static final String CREATE_PROPERTY_TOOLTIP = "sftcore.item.wildcard_pattern.filter.property.tooltip";
    @RegisterLanguage("Flag")
    private static final String CREATE_FLAG = "sftcore.item.wildcard_pattern.filter.flag";
    @RegisterLanguage("(ADVANCED) Create a filter of materials with the given flag")
    private static final String CREATE_FLAGS_TOOLTIP = "sftcore.item.wildcard_pattern.filter.flag.tooltip";
    @RegisterLanguage("Delete this filter")
    private static final String DELETE_TOOLTIP = "sftcore.item.wildcard_pattern.filter.delete.tooltip";
    @RegisterLanguage("Toggle the filter to a whitelist")
    private static final String TO_WHITELIST = "sftcore.item.wildcard_pattern.filter.to_whitelist";
    @RegisterLanguage("Toggle the filter to a blacklist")
    private static final String TO_BLACKLIST = "sftcore.item.wildcard_pattern.filter.to_blacklist";

    public WildcardFilterFancyConfigurator(WildcardPatternLogic logic, Consumer<ItemStack> onSave) {
        this.logic = logic;
        this.onSave = onSave;
    }

    @Override
    public Widget createMainPage(WildcardEditorWidget ui) {
        this.editor = ui;
        WidgetGroup global = new WidgetGroup(0, 0, 158, 128);
        this.componentList = new WildcardComponentListGroup<>(this.logic.getFilterComponents(), 0, 0, 158);
        this.componentList
            .setLineStyle(
                (i, group) -> {
                    group.addWidget(
                        new ButtonWidget(138, 5, 14, 14, cd -> this.componentList.removeComponent(i))
                            .setBackground(new IGuiTexture[]{WildcardGuiTextures.BUTTON, WildcardGuiTextures.CLOSE_ICON})
                            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.filter.delete.tooltip")})
                    );
                    IWildcardFilterComponent component = this.componentList.getComponents().get(i);
                    group.addWidget(this.createWhitelistButton(component).setId("wildcard_toggle_filter_" + i));
                }
            );
        ButtonWidget saveBtn = this.createBottomBtn(Component.translatable("sftcore.item.wildcard_pattern.filter.save"), 126, cd -> this.save());
        saveBtn.setId("wildcard_save_filter");
        Widget createSimple = this.createBottomBtn(
                Component.translatable("sftcore.item.wildcard_pattern.filter.single"), 2, cd -> this.componentList.addComponent(SimpleFilterComponent.empty())
            )
            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.filter.single.tooltip")});
        Widget createProperty = this.createBottomBtn(
                Component.translatable("sftcore.item.wildcard_pattern.filter.property"),
                37,
                cd -> this.componentList.addComponent(PropertyFilterComponent.empty())
            )
            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.filter.property.tooltip")});
        Widget createFlag = this.createBottomBtn(
                Component.translatable("sftcore.item.wildcard_pattern.filter.flag"), 72, cd -> this.componentList.addComponent(FlagFilterComponent.empty())
            )
            .setHoverTooltips(new Component[]{Component.translatable("sftcore.item.wildcard_pattern.filter.flag.tooltip")});
        createFlag.setId("wildcard_add_flag_filter");
        DraggableScrollableWidgetGroup scroll = new DraggableScrollableWidgetGroup(0, 0, 158, 104).setDraggable(false).setScrollable(true).setUseScissor(true);
        scroll.setId("wildcard_scroll_filter");
        scroll.addWidget(this.componentList);
        global.addWidget(scroll);
        global.addWidget(saveBtn);
        global.addWidget(createSimple);
        global.addWidget(createProperty);
        global.addWidget(createFlag);
        return global;
    }

    @Override
    public IGuiTexture getTabIcon() {
        return new ItemStackTexture(new ItemStack[]{ChemicalHelper.get(TagPrefix.dust.value(), GTMaterials.Aluminium.value())});
    }

    @Override
    public Component getTitle() {
        return Component.translatable("sftcore.item.wildcard_pattern.filter.title");
    }

    private ButtonWidget createBottomBtn(Component label, int x, Consumer<ClickData> onPressed) {
        return new ButtonWidget(
            x, 108, 30, 20, new GuiTextureGroup(new IGuiTexture[]{ResourceBorderTexture.BUTTON_COMMON.copy(), new TextTexture(label.getString())}), onPressed
        );
    }

    private ButtonWidget createWhitelistButton(IWildcardFilterComponent component) {
        ButtonWidget toggle = new ButtonWidget(120, 5, 14, 14, cd -> {
        });
        toggle.setOnPressCallback(cd -> {
            boolean cur = component.isWhitelist();
            component.setWhitelist(!cur);
            this.setButtonWhitelist(toggle, !cur);
        });
        this.setButtonWhitelist(toggle, component.isWhitelist());
        return toggle;
    }

    private void setButtonWhitelist(ButtonWidget button, boolean whitelist) {
        button.setBackground(
            new IGuiTexture[]{WildcardGuiTextures.BUTTON, new TextTexture(whitelist ? "W" : "B").setColor(ColorPattern.DARK_GRAY.color).setDropShadow(false)}
        );
        button.setHoverTooltips(
            new Component[]{
                whitelist
                    ? Component.translatable("sftcore.item.wildcard_pattern.filter.to_blacklist")
                    : Component.translatable("sftcore.item.wildcard_pattern.filter.to_whitelist")
            }
        );
    }

    private void save() {
        if (this.editor.isValidEditingItem()) {
            ArrayList<IWildcardFilterComponent> components = this.componentList.getComponents();
            components.forEach(IWildcardComponentUI::onSave);
            ItemStack stack = this.logic.setFilterComponents(components);
            this.onSave.accept(stack);
        }
    }
}
