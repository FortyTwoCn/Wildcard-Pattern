package org.leodreamer.wildcard_pattern.wildcard;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;

public class WildcardPatternLogic {
    private final ItemStack stack;
    private final Provider registries;

    private WildcardPatternLogic(ItemStack stack, Provider registries) {
        this.stack = stack;
        this.registries = registries;
    }

    public static WildcardPatternLogic on(ItemStack stack, Provider registries) {
        return new WildcardPatternLogic(stack, registries);
    }

    @NotNull
    public List<IWildcardIOComponent> getIOComponents(WildcardPatternLogic.IO io) {
        return WildcardSerializers.fromNbtIO(io, ((CustomData)this.stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag(), this.registries);
    }

    public ItemStack setIOComponents(WildcardPatternLogic.IO io, @NotNull List<IWildcardIOComponent> components) {
        CustomData.update(DataComponents.CUSTOM_DATA, this.stack, tag -> WildcardSerializers.toNbtIO(components, io, tag, this.registries));
        return this.stack;
    }

    @NotNull
    public List<IWildcardFilterComponent> getFilterComponents() {
        return WildcardSerializers.fromNbtFilter(((CustomData)this.stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag(), this.registries);
    }

    public ItemStack setFilterComponents(@NotNull List<IWildcardFilterComponent> components) {
        CustomData.update(DataComponents.CUSTOM_DATA, this.stack, tag -> WildcardSerializers.toNbtFilter(components, tag, this.registries));
        return this.stack;
    }

    @Nullable
    public GenericStack[] getIOStacks(WildcardPatternLogic.IO io, Material material) {
        List<IWildcardIOComponent> components = this.getIOComponents(io);
        if (components.isEmpty()) {
            return null;
        } else {
            ArrayList<GenericStack> stacks = new ArrayList<>();

            for (IWildcardIOComponent component : components) {
                GenericStack stack = component.apply(material);
                if (stack == null) {
                    return null;
                }

                stacks.add(stack);
            }

            return stacks.toArray(new GenericStack[0]);
        }
    }

    public boolean test(Material material) {
        for (IWildcardFilterComponent component : this.getFilterComponents()) {
            if (!component.test(material)) {
                return false;
            }
        }

        return true;
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level) {
        return GTRegistries.MATERIALS.stream().filter(this::test).map(material -> {
            GenericStack[] input = this.getIOStacks(WildcardPatternLogic.IO.IN, material);
            GenericStack[] output = this.getIOStacks(WildcardPatternLogic.IO.OUT, material);
            if (input != null && output != null && input.length != 0 && output.length != 0) {
                ItemStack item = PatternDetailsHelper.encodeProcessingPattern(List.of(input), List.of(output));
                return PatternDetailsHelper.decodePattern(item, level);
            } else {
                return null;
            }
        }).filter(Objects::nonNull);
    }

    public static Stream<IPatternDetails> decodePatterns(ItemStack stack, Level level) {
        return on(stack, level.registryAccess()).generateAllPatterns(level);
    }

    public static enum IO {
        IN("in"),
        OUT("out");

        public final String key;

        private IO(String key) {
            this.key = key;
        }
    }
}
