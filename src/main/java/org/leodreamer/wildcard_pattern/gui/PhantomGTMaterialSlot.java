package org.leodreamer.wildcard_pattern.gui;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.FluidProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.lowdragmc.lowdraglib.gui.widget.PhantomSlotWidget;
import java.util.function.Predicate;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class PhantomGTMaterialSlot extends PhantomSlotWidget {
    private final Predicate<Material> validator;

    public PhantomGTMaterialSlot(IItemHandlerModifiable itemHandler, int slotIndex, int xPosition, int yPosition, Predicate<Material> validator) {
        super(itemHandler, slotIndex, xPosition, yPosition);
        this.validator = validator;
    }

    public void setMaterial(Material material) {
        Slot handler = this.getHandler();
        if (handler != null) {
            handler.set(findExampleForMaterial(material));
        }
    }

    public Material getMaterial() {
        Slot handler = this.getHandler();
        return handler == null ? null : getItemMaterial(handler.getItem());
    }

    private static Material getItemMaterial(ItemStack stack) {
        MaterialEntry entry = ChemicalHelper.getMaterialEntry(stack.getItem());
        if (entry != null && entry.material() != null) {
            return entry.material();
        } else {
            if (stack.getItem() instanceof BucketItem bucket) {
                Material material = ChemicalHelper.getMaterial(bucket.content);
                if (material != null) {
                    return material;
                }
            }

            return null;
        }
    }

    public void onSlotChanged() {
        super.onSlotChanged();
        this.validator.test(this.getMaterial());
    }

    private static ItemStack findExampleForMaterial(Material material) {
        if (material == null) {
            return ItemStack.EMPTY;
        } else {
            ItemStack dust = ChemicalHelper.get(TagPrefix.dust.value(), material);
            if (!dust.isEmpty()) {
                return dust;
            } else {
                try {
                    Fluid fluid = material.getFluid();
                    return fluid.getBucket().getDefaultInstance();
                } catch (Exception missingFluid) {
                    for (TagPrefix tag : GTRegistries.TAG_PREFIXES) {
                        ItemStack stack = ChemicalHelper.get(tag, material);
                        if (!stack.isEmpty()) {
                            return stack;
                        }
                    }

                    for (FluidStorageKey tagx : FluidStorageKey.allKeys()) {
                        try {
                            Fluid fluidx = ((FluidProperty)material.getProperty(PropertyKey.FLUID)).getStorage().get(tagx);
                            if (fluidx != null) {
                                return fluidx.getBucket().getDefaultInstance();
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    return ItemStack.EMPTY;
                }
            }
        }
    }
}
