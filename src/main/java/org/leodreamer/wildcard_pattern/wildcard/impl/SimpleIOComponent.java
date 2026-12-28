package org.leodreamer.wildcard_pattern.wildcard.impl;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.lowdragmc.lowdraglib.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.PhantomSlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.NaiveItemTransfer;
import org.leodreamer.wildcard_pattern.gui.WildcardLongAmountField;
import org.leodreamer.wildcard_pattern.wildcard.WildcardSerializers;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;

public class SimpleIOComponent implements IWildcardIOComponent {
    @Nullable
    private GenericStack stack;
    private long amount;
    private SlotWidget itemSlot;
    private TextFieldWidget amountEdit;
    private static final IGuiTexture GROUP_BG = ResourceBorderTexture.BUTTON_COMMON.copy().setColor(ColorPattern.CYAN.color);

    public static SimpleIOComponent empty() {
        return new SimpleIOComponent(null);
    }

    public SimpleIOComponent(@Nullable GenericStack stack) {
        this.stack = stack;
        this.amount = stack == null ? 1L : Math.max(1L, stack.amount());
    }

    @Override
    public GenericStack apply(Material material) {
        if (this.stack == null) {
            return null;
        } else {
            if (this.stack.what() instanceof AEItemKey item && item.getItem() instanceof BucketItem bucket) {
                AEFluidKey key = AEFluidKey.of(bucket.content);
                return key == null ? null : new GenericStack(key, this.stack.amount());
            }

            return this.stack;
        }
    }

    public IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> getSerializer() {
        return WildcardSerializers.IO_SIMPLE;
    }

    @Override
    public void createUILine(WidgetGroup line) {
        line.setBackground(new IGuiTexture[]{GROUP_BG});
        this.itemSlot = new PhantomSlotWidget(new NaiveItemTransfer(), 0, 3, 3);
        this.itemSlot.setId("wildcard_simple_item");
        if (this.stack != null) {
            Slot handler = this.itemSlot.getHandler();
            if (handler != null) {
                handler.set(this.stack.what() instanceof AEItemKey item ? item.toStack(1) : GenericStack.wrapInItemStack(this.stack));
            }
        }

        this.amountEdit = new WildcardLongAmountField(80, 5, 50, 15, this::getAmount, this::setAmount);
        this.amountEdit.setCurrentString(this.amount).setId("wildcard_simple_quantity");
        line.addWidget(this.itemSlot);
        line.addWidget(new LabelWidget(70, 7, "x"));
        line.addWidget(this.amountEdit);
    }

    private String getAmount() {
        return Long.toString(this.amount);
    }

    private void setAmount(String str) {
        this.amount = Long.parseLong(str);
        if (this.stack != null) {
            this.stack = new GenericStack(this.stack.what(), this.amount);
        }
    }

    @Override
    public void onSave() {
        Slot handler = this.itemSlot.getHandler();
        if (handler != null) {
            ItemStack itemStack = handler.getItem().copy();
            this.amount = Long.parseLong(this.amountEdit.getCurrentString());
            GenericStack genericStack = GenericStack.fromItemStack(itemStack);
            this.stack = genericStack == null ? null : new GenericStack(genericStack.what(), this.amount);
        }
    }

    @Override
    public String toString() {
        return "Component " + this.stack;
    }

    public static class Serializer implements IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> {
        @Override
        public String key() {
            return "simple";
        }

        @NotNull
        public CompoundTag serialize(IWildcardIOComponent component, Provider registries) {
            return GenericStack.writeTag(registries, ((SimpleIOComponent)component).stack);
        }

        @NotNull
        public SimpleIOComponent deserialize(CompoundTag nbt, Provider registries) {
            GenericStack stack = GenericStack.readTag(registries, nbt);
            return stack == null ? SimpleIOComponent.empty() : new SimpleIOComponent(stack);
        }
    }
}
