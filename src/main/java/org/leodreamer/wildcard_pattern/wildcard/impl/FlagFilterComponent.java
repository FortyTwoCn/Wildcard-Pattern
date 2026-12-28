package org.leodreamer.wildcard_pattern.wildcard.impl;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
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
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.api.IMaterial;
import org.leodreamer.wildcard_pattern.gui.NaiveItemTransfer;
import org.leodreamer.wildcard_pattern.gui.PhantomGTMaterialSlot;
import org.leodreamer.wildcard_pattern.gui.WildcardGuiTextures;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;

@DataGenScanned
public class FlagFilterComponent implements IWildcardFilterComponent {
    private Material example;
    @Nullable
    private MaterialFlag flag;
    private boolean whitelist;
    private PhantomGTMaterialSlot exampleSlot;
    private SelectorWidget flagSelector;
    private WidgetGroup parent = null;
    private static final IGuiTexture GROUP_BG_WHITE = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.PINK.color);
    private static final IGuiTexture GROUP_BG_BLACK = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.PURPLE.color);
    @RegisterLanguage("no flag")
    private static final String NO_FLAG = "sftcore.item.wildcard_pattern.filter.flag.no_flag";

    public static FlagFilterComponent empty() {
        return new FlagFilterComponent(null, null, false);
    }

    public FlagFilterComponent(@Nullable MaterialFlag flag, Material example, boolean whitelist) {
        this.example = example;
        this.flag = flag;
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
        return this.flag == null ? true : this.whitelist == material.hasFlag(this.flag);
    }

    @Override
    public void createUILine(WidgetGroup line) {
        line.setBackground(new IGuiTexture[]{this.whitelist ? GROUP_BG_WHITE : GROUP_BG_BLACK});
        this.parent = line;
        this.flagSelector = new FlagFilterComponent.MySelectorWidget(25, 5, 80, 15, getMaterialFlagNames(this.example));
        this.flagSelector.setOnChanged(this::updateFlag);
        this.exampleSlot = new PhantomGTMaterialSlot(new NaiveItemTransfer(), 0, 3, 3, this::changeExample);
        if (this.example != null) {
            this.exampleSlot.setMaterial(this.example);
        }

        if (this.flag != null) {
            this.flagSelector.setValue(this.flag.toString());
        }

        line.addWidget(this.exampleSlot);
        line.addWidget(this.flagSelector);
    }

    public IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> getSerializer() {
        return WildcardSerializers.FILTER_FLAG;
    }

    private boolean changeExample(Material material) {
        boolean ok = material != null;
        if (ok) {
            this.example = material;
            List<String> flags = getMaterialFlagNames(material);
            this.flagSelector.setCandidates(flags);
            this.flagSelector.setValue(flags.get(0));
            this.updateFlag(flags.get(0));
        }

        return ok;
    }

    private void updateFlag(String flagName) {
        if (flagName != null && !flagName.isEmpty()) {
            this.flag = MaterialFlag.getByName(flagName);
        } else {
            this.flag = null;
        }
    }

    @Override
    public void onSave() {
        this.example = this.exampleSlot.getMaterial();
        this.updateFlag(this.flagSelector.getValue());
    }

    private static List<String> getMaterialFlagNames(Material material) {
        Set<MaterialFlag> flags = material == null ? Set.of() : ((IMaterial) (Object) material).wildcard$getFlags();
        return flags.isEmpty()
            ? List.of(Component.translatable("sftcore.item.wildcard_pattern.filter.flag.no_flag").getString())
            : flags.stream().<String>map(MaterialFlag::toString).toList();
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
            return "flag";
        }

        @NotNull
        public CompoundTag serialize(IWildcardFilterComponent component, Provider registries) {
            CompoundTag tag = new CompoundTag();
            FlagFilterComponent simple = (FlagFilterComponent)component;
            tag.putBoolean("whitelist", simple.whitelist);
            tag.putString("example", simple.example == null ? "" : simple.example.getResourceLocation().toString());
            if (simple.flag != null) {
                tag.putString("flag", simple.flag.toString());
            }

            return tag;
        }

        @NotNull
        public IWildcardFilterComponent deserialize(CompoundTag nbt, Provider registries) {
            boolean whitelist = nbt.getBoolean("whitelist");
            String materialId = nbt.getString("example");
            String flagName = nbt.getString("flag");
            MaterialFlag flag = null;
            if (!flagName.isEmpty()) {
                flag = MaterialFlag.getByName(flagName);
            }

            Material material = (Material)GTRegistries.MATERIALS.get(ResourceLocation.tryParse(materialId));
            return new FlagFilterComponent(flag, material, whitelist);
        }
    }
}
