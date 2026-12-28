package org.leodreamer.wildcard_pattern.gui;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.gui.widget.PhantomSlotWidget;
import java.util.function.Predicate;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class PhantomGTTagSlot extends PhantomSlotWidget {
    private final Predicate<GenericGTTag> validator;

    public PhantomGTTagSlot(IItemHandlerModifiable itemHandler, int slotIndex, int xPosition, int yPosition, Predicate<GenericGTTag> validator) {
        super(itemHandler, slotIndex, xPosition, yPosition);
        this.validator = validator;
    }

    public void setTag(GenericGTTag tag) {
        Slot handler = this.getHandler();
        if (handler != null) {
            handler.set(findExampleForTag(tag));
        }
    }

    public GenericGTTag getTag() {
        Slot handler = this.getHandler();
        return handler == null ? GenericGTTag.EMPTY : getItemTag(handler.getItem());
    }

    public void onSlotChanged() {
        super.onSlotChanged();
        this.validator.test(this.getTag());
    }

    private static ItemStack findExampleForTag(GenericGTTag tag) {
        for (Material mat : GTRegistries.MATERIALS) {
            ItemStack stack = tag.createItemOrBucket(mat);
            if (!stack.isEmpty()) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    private static GenericGTTag getItemTag(ItemStack stack) {
        return GenericGTTag.fromItemOrBucket(stack.getItem());
    }
}
