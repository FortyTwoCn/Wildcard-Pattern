package org.leodreamer.wildcard_pattern.wildcard.impl;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.leodreamer.wildcard_pattern.gui.NaiveItemTransfer;
import org.leodreamer.wildcard_pattern.gui.PhantomGTMaterialSlot;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;

@DataGenScanned
public class SimpleFilterComponent implements IWildcardFilterComponent {
    private Material material;
    private boolean whitelist;
    private PhantomGTMaterialSlot materialSlot;
    private LabelWidget materialLabel;
    private WidgetGroup parent = null;
    private static final IGuiTexture GROUP_BG_WHITE = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.LIGHT_BLUE.color);
    private static final IGuiTexture GROUP_BG_BLACK = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.BLUE.color);
    @RegisterLanguage("No material")
    private static final String NO_MATERIAL = "sftcore.item.wildcard_pattern.filter.simple.no_material";

    public static SimpleFilterComponent empty() {
        return new SimpleFilterComponent(null, false);
    }

    public SimpleFilterComponent(Material material, boolean whitelist) {
        this.material = material;
        this.whitelist = whitelist;
    }

    @Override
    public void setWhitelist(boolean whiteList) {
        this.whitelist = whiteList;
        if (this.parent != null) {
            this.parent.setBackground(new IGuiTexture[]{whiteList ? GROUP_BG_WHITE : GROUP_BG_BLACK});
        }
    }

    public boolean test(Material material) {
        return this.whitelist == (this.material == material);
    }

    @Override
    public void createUILine(WidgetGroup line) {
        line.setBackground(new IGuiTexture[]{this.whitelist ? GROUP_BG_WHITE : GROUP_BG_BLACK});
        this.parent = line;
        this.materialLabel = new LabelWidget(25, 7, getMaterialString(this.material));
        this.materialSlot = new PhantomGTMaterialSlot(new NaiveItemTransfer(), 0, 3, 3, this::updateMaterial);
        if (this.material != null) {
            this.materialSlot.setMaterial(this.material);
        }

        line.addWidget(this.materialSlot);
        line.addWidget(this.materialLabel);
    }

    public IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> getSerializer() {
        return WildcardSerializers.FILTER_SIMPLE;
    }

    private boolean updateMaterial(Material material) {
        boolean ok = material != null;
        if (ok) {
            this.material = material;
            this.materialLabel.setText(getMaterialString(material));
        }

        return ok;
    }

    @Override
    public void onSave() {
        this.updateMaterial(this.materialSlot.getMaterial());
    }

    private static String getMaterialString(Material material) {
        return material == null
            ? Component.translatable("sftcore.item.wildcard_pattern.filter.simple.no_material").getString()
            : material.getLocalizedName().getString();
    }

    @Override
    public boolean isWhitelist() {
        return this.whitelist;
    }

    public static class Serializer implements IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> {
        @Override
        public String key() {
            return "simple";
        }

        @NotNull
        public CompoundTag serialize(IWildcardFilterComponent component, Provider registries) {
            CompoundTag tag = new CompoundTag();
            SimpleFilterComponent simple = (SimpleFilterComponent)component;
            tag.putBoolean("whitelist", simple.whitelist);
            tag.putString("material", simple.material == null ? "" : simple.material.getResourceLocation().toString());
            return tag;
        }

        @NotNull
        public IWildcardFilterComponent deserialize(CompoundTag nbt, Provider registries) {
            boolean whitelist = nbt.getBoolean("whitelist");
            String materialId = nbt.getString("material");
            Material material = (Material)GTRegistries.MATERIALS.get(ResourceLocation.tryParse(materialId));
            return new SimpleFilterComponent(material, whitelist);
        }
    }
}
