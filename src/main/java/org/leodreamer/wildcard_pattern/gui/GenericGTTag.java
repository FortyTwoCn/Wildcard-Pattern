package org.leodreamer.wildcard_pattern.gui;

import com.google.common.base.CaseFormat;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.FluidProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.item.GTBucketItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GenericGTTag {
    @Nullable
    private final TagPrefix itemTag;
    @Nullable
    private final FluidStorageKey fluidTag;
    private final GenericGTTag.GenericType type;
    @Nullable
    public static final TagPrefix ITEM_NULL = null;
    public static final GenericGTTag EMPTY = new GenericGTTag(GenericGTTag.GenericType.ITEM, null, null);

    private GenericGTTag(GenericGTTag.GenericType type, TagPrefix itemTag, @Nullable FluidStorageKey fluidTag) {
        this.type = type;
        this.itemTag = itemTag;
        this.fluidTag = fluidTag;
    }

    public static GenericGTTag item(@Nullable TagPrefix itemTag) {
        return itemTag == null ? EMPTY : new GenericGTTag(GenericGTTag.GenericType.ITEM, itemTag, null);
    }

    public static GenericGTTag fluid(@Nullable FluidStorageKey fluidTag) {
        return new GenericGTTag(GenericGTTag.GenericType.FLUID, null, fluidTag);
    }

    public String name() {
        if (this.type == GenericGTTag.GenericType.ITEM) {
            return this.itemTag == null ? "null" : this.itemTag.name;
        } else {
            return this.fluidTag != null ? this.fluidTag.getResourceLocation().getPath() : "null";
        }
    }

    public GenericStack toGenericStack(Material material, long amount) {
        if (amount <= 0L) {
            return null;
        } else if (this.type == GenericGTTag.GenericType.ITEM) {
            if (this.itemTag == null) {
                return null;
            } else {
                AEItemKey key = AEItemKey.of(ChemicalHelper.get(this.itemTag, material));
                return key == null ? null : new GenericStack(key, amount);
            }
        } else {
            Fluid fluid = getFluidByKey(material, this.fluidTag);
            AEFluidKey key = fluid == null ? null : AEFluidKey.of(fluid);
            return key == null ? null : new GenericStack(key, amount);
        }
    }

    public CompoundTag toNBT() {
        CompoundTag tag = new CompoundTag();
        if (this.type == GenericGTTag.GenericType.ITEM) {
            tag.putString(GenericGTTag.GenericType.ITEM.key, this.itemTag == null ? "null" : this.itemTag.name);
        } else if (this.fluidTag != null) {
            tag.putString(GenericGTTag.GenericType.FLUID.key, this.fluidTag.getResourceLocation().toString());
        }

        return tag;
    }

    /** Handles legacy lowerCamel names as well as registry identifiers. */
    @Nullable
    static ResourceLocation prefixId(String name) {
        if (name.isEmpty() || name.equals("null")) return null;
        return ResourceLocation.tryParse(name.contains(":") ? name
                : "gtceu:" + CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, name));
    }

    @Nullable
    static TagPrefix resolvePrefix(String name) {
        ResourceLocation id = prefixId(name);
        if (id == null) return null;
        TagPrefix prefix = GTRegistries.TAG_PREFIXES.get(id);
        if (prefix != null) return prefix;
        for (TagPrefix candidate : GTRegistries.TAG_PREFIXES) {
            if (name.equals(candidate.name)) return candidate;
        }
        return null;
    }

    public static GenericGTTag fromNBT(CompoundTag tag) {
        if (!tag.contains(GenericGTTag.GenericType.ITEM.key)) {
            if (tag.contains(GenericGTTag.GenericType.FLUID.key)) {
                ResourceLocation rl = ResourceLocation.tryParse(tag.getString(GenericGTTag.GenericType.FLUID.key));
                if (rl == null) {
                    return EMPTY;
                } else {
                    FluidStorageKey fluid = FluidStorageKey.getByName(rl);
                    return fluid(fluid);
                }
            } else {
                return EMPTY;
            }
        } else {
            TagPrefix item = resolvePrefix(tag.getString(GenericGTTag.GenericType.ITEM.key));
            return item(item);
        }
    }

    @NotNull
    public ItemStack createItemOrBucket(Material material) {
        if (this.type == GenericGTTag.GenericType.ITEM) {
            return this.itemTag == null ? ItemStack.EMPTY : ChemicalHelper.get(this.itemTag, material);
        } else {
            Fluid fluid = getFluidByKey(material, this.fluidTag);
            return fluid == null ? ItemStack.EMPTY : new ItemStack(fluid.getBucket());
        }
    }

    public static GenericGTTag fromItemOrBucket(Item item) {
        if (!(item instanceof BucketItem bucket)) {
            MaterialEntry entry = ChemicalHelper.getMaterialEntry(item);
            TagPrefix tag = entry == null ? null : entry.tagPrefix();
            return item(tag == null ? ITEM_NULL : tag);
        } else {
            Fluid fluid = bucket.content;
            if (bucket instanceof GTBucketItem gtBucket) {
                Material material = ChemicalHelper.getMaterial(fluid);
                if (material == null) {
                    return fluid(FluidStorageKeys.LIQUID);
                }

                for (FluidStorageKey key : FluidStorageKey.allKeys()) {
                    if (fluid == getFluidByKey(material, key)) {
                        return fluid(key);
                    }
                }
            }

            return fluid(FluidStorageKeys.LIQUID);
        }
    }

    @Nullable
    private static Fluid getFluidByKey(Material material, FluidStorageKey tag) {
        try {
            return ((FluidProperty)material.getProperty(PropertyKey.FLUID)).getStorage().get(tag);
        } catch (Exception exception) {
            return null;
        }
    }

    public static enum GenericType {
        ITEM("item"),
        FLUID("fluid");

        public final String key;

        private GenericType(String key) {
            this.key = key;
        }
    }
}
