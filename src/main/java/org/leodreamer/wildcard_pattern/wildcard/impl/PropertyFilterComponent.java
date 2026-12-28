package org.leodreamer.wildcard_pattern.wildcard.impl;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.widget.SelectorWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.leodreamer.wildcard_pattern.api.IMaterialProperties;
import org.leodreamer.wildcard_pattern.gui.NaiveItemTransfer;
import org.leodreamer.wildcard_pattern.gui.PhantomGTMaterialSlot;
import org.leodreamer.wildcard_pattern.gui.WildcardGuiTextures;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;

@DataGenScanned
public class PropertyFilterComponent implements IWildcardFilterComponent {
    private Material example;
    @NotNull
    private PropertyKey<?> property;
    private boolean whitelist;
    private PhantomGTMaterialSlot exampleSlot;
    private SelectorWidget propertySelector;
    private WidgetGroup parent = null;
    private static final IGuiTexture GROUP_BG_WHITE = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.YELLOW.color);
    private static final IGuiTexture GROUP_BG_BLACK = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.ORANGE.color);
    private static final PropertyKey<?>[] ALL_PROPERTY_KEYS = new PropertyKey[]{
        PropertyKey.EMPTY,
        PropertyKey.BLAST,
        PropertyKey.ALLOY_BLAST,
        PropertyKey.DUST,
        PropertyKey.FLUID_PIPE,
        PropertyKey.FLUID,
        PropertyKey.GEM,
        PropertyKey.INGOT,
        PropertyKey.POLYMER,
        PropertyKey.ITEM_PIPE,
        PropertyKey.ORE,
        PropertyKey.TOOL,
        PropertyKey.ROTOR,
        PropertyKey.WIRE,
        PropertyKey.WOOD,
        PropertyKey.HAZARD
    };
    @RegisterLanguage("no property")
    private static final String NO_PROPERTY = "sftcore.item.wildcard_pattern.filter.property.no_property";

    public static PropertyFilterComponent empty() {
        return new PropertyFilterComponent(PropertyKey.EMPTY, null, false);
    }

    public PropertyFilterComponent(@NotNull PropertyKey<?> property, Material example, boolean whitelist) {
        this.example = example;
        this.property = property;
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
        return this.whitelist == material.hasProperty(this.property);
    }

    @Override
    public void createUILine(WidgetGroup line) {
        line.setBackground(new IGuiTexture[]{this.whitelist ? GROUP_BG_WHITE : GROUP_BG_BLACK});
        this.parent = line;
        this.propertySelector = new PropertyFilterComponent.MySelectorWidget(25, 5, 80, 15, getMaterialPropertyNames(this.example));
        this.propertySelector.setOnChanged(this::updateProperty);
        this.exampleSlot = new PhantomGTMaterialSlot(new NaiveItemTransfer(), 0, 3, 3, this::changeExample);
        if (this.example != null) {
            this.exampleSlot.setMaterial(this.example);
        }

        this.propertySelector.setValue(this.property.toString());
        line.addWidget(this.exampleSlot);
        line.addWidget(this.propertySelector);
    }

    public IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> getSerializer() {
        return WildcardSerializers.FILTER_PROPERTY;
    }

    private boolean changeExample(Material material) {
        boolean ok = material != null;
        if (ok) {
            this.example = material;
            List<String> flags = getMaterialPropertyNames(material);
            this.propertySelector.setCandidates(flags);
            this.propertySelector.setValue(flags.get(0));
            this.updateProperty(flags.get(0));
        }

        return ok;
    }

    private void updateProperty(String propName) {
        if (propName != null && !propName.isEmpty()) {
            this.property = getPropertyByName(propName);
        } else {
            this.property = PropertyKey.EMPTY;
        }
    }

    private static PropertyKey<?> getPropertyByName(String propName) {
        for (PropertyKey<?> key : ALL_PROPERTY_KEYS) {
            if (key.toString().equalsIgnoreCase(propName)) {
                return key;
            }
        }

        return PropertyKey.EMPTY;
    }

    @Override
    public void onSave() {
        this.example = this.exampleSlot.getMaterial();
        this.updateProperty(this.propertySelector.getValue());
    }

    private static List<String> getMaterialPropertyNames(Material material) {
        Set<PropertyKey<?>> flags = material == null ? Set.of() : ((IMaterialProperties)material.getProperties()).wildcard$getProperties();
        return flags.isEmpty()
            ? List.of(Component.translatable("sftcore.item.wildcard_pattern.filter.property.no_property").getString())
            : flags.stream().<String>map(PropertyKey::toString).toList();
    }

    @Override
    public boolean isWhitelist() {
        return this.whitelist;
    }

    private static class MySelectorWidget extends SelectorWidget {
        public MySelectorWidget(int x, int y, int width, int height, List<String> candidates) {
            super(x, y, width, height, candidates, ColorPattern.WHITE.color);
            this.button.setBackground(new IGuiTexture[]{WildcardGuiTextures.BUTTON});
            this.textTexture.setColor(ColorPattern.DARK_GRAY.color);
        }
    }

    public static class Serializer implements IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> {
        @Override
        public String key() {
            return "property";
        }

        @NotNull
        public CompoundTag serialize(IWildcardFilterComponent component, Provider registries) {
            CompoundTag tag = new CompoundTag();
            PropertyFilterComponent simple = (PropertyFilterComponent)component;
            tag.putBoolean("whitelist", simple.whitelist);
            tag.putString("example", simple.example == null ? "" : simple.example.getResourceLocation().toString());
            tag.putString("flag", simple.property.toString());
            return tag;
        }

        @NotNull
        public IWildcardFilterComponent deserialize(CompoundTag nbt, Provider registries) {
            boolean whitelist = nbt.getBoolean("whitelist");
            String materialId = nbt.getString("example");
            PropertyKey<?> flag = PropertyFilterComponent.getPropertyByName(nbt.getString("flag"));
            Material material = (Material)GTRegistries.MATERIALS.get(ResourceLocation.tryParse(materialId));
            return new PropertyFilterComponent(flag, material, whitelist);
        }
    }
}
