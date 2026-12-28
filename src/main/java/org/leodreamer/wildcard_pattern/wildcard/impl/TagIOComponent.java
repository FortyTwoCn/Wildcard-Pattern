package org.leodreamer.wildcard_pattern.wildcard.impl;

import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.lowdragmc.lowdraglib.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;
import org.leodreamer.wildcard_pattern.gui.GenericGTTag;
import org.leodreamer.wildcard_pattern.gui.NaiveItemTransfer;
import org.leodreamer.wildcard_pattern.gui.PhantomGTTagSlot;
import org.leodreamer.wildcard_pattern.gui.WildcardLongAmountField;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;

public class TagIOComponent implements IWildcardIOComponent {
    private GenericGTTag tag;
    private long amount;
    private PhantomGTTagSlot tagSlot;
    private LabelWidget tagLabel;
    private TextFieldWidget amountEdit;
    private static final IGuiTexture GROUP_BG = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.PURPLE.color);

    public static TagIOComponent empty() {
        return new TagIOComponent(GenericGTTag.EMPTY, 1L);
    }

    public TagIOComponent(GenericGTTag tag, long amount) {
        this.tag = tag;
        this.amount = amount;
    }

    @Override
    public GenericStack apply(Material material) {
        return this.tag.toGenericStack(material, this.amount);
    }

    public IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> getSerializer() {
        return WildcardSerializers.IO_TAG;
    }

    @Override
    public void createUILine(WidgetGroup line) {
        line.setBackground(new IGuiTexture[]{GROUP_BG});
        this.tagLabel = new LabelWidget(25, 7, this.tag.name());
        this.tagSlot = new PhantomGTTagSlot(new NaiveItemTransfer(), 0, 3, 3, this::updateTag);
        this.tagSlot.setId("wildcard_tag_item");
        if (this.tag != GenericGTTag.EMPTY) {
            this.tagSlot.setTag(this.tag);
        }

        this.amountEdit = new WildcardLongAmountField(80, 5, 50, 15, this::getAmount, this::setAmount);
        this.amountEdit.setCurrentString(this.amount).setId("wildcard_tag_quantity");
        line.addWidget(this.tagSlot);
        line.addWidget(this.tagLabel);
        line.addWidget(new LabelWidget(70, 7, "x"));
        line.addWidget(this.amountEdit);
    }

    private boolean updateTag(GenericGTTag tag) {
        boolean ok = tag != GenericGTTag.EMPTY;
        if (ok) {
            this.tagLabel.setText(tag.name());
            this.tag = tag;
        }

        return ok;
    }

    private String getAmount() {
        return Long.toString(this.amount);
    }

    private void setAmount(String str) {
        this.amount = Long.parseLong(str);
    }

    @Override
    public void onSave() {
        this.updateTag(this.tagSlot.getTag());
        this.amount = Long.parseLong(this.amountEdit.getCurrentString());
    }

    @Override
    public String toString() {
        return "Component " + this.tag.name() + " x " + this.amount;
    }

    public static class Serializer implements IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> {
        @Override
        public String key() {
            return "tag_prefix";
        }

        @NotNull
        public CompoundTag serialize(IWildcardIOComponent component, Provider registries) {
            TagIOComponent tagComponent = (TagIOComponent)component;
            CompoundTag nbt = new CompoundTag();
            nbt.put("tag", tagComponent.tag.toNBT());
            nbt.putLong("amount", tagComponent.amount);
            return nbt;
        }

        @NotNull
        public IWildcardIOComponent deserialize(CompoundTag nbt, Provider registries) {
            long amount = Math.max(1L, nbt.getLong("amount"));
            if (nbt.get("tag") instanceof CompoundTag tagNBT) {
                GenericGTTag tag = GenericGTTag.fromNBT(tagNBT);
                return new TagIOComponent(tag, amount);
            } else {
                return TagIOComponent.empty();
            }
        }
    }
}
