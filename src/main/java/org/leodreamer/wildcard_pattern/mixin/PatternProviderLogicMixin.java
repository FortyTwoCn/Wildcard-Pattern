package org.leodreamer.wildcard_pattern.mixin;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.IPatternDetails.IInput;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.util.inv.AppEngInternalInventory;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.leodreamer.wildcard_pattern.WildcardItems;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PatternProviderLogic.class})
public abstract class PatternProviderLogicMixin {
    @Shadow(
        remap = false
    )
    @Final
    private List<IPatternDetails> patterns;
    @Shadow(
        remap = false
    )
    @Final
    private Set<AEKey> patternInputs;
    @Shadow(
        remap = false
    )
    @Final
    private AppEngInternalInventory patternInventory;
    @Shadow(
        remap = false
    )
    @Final
    private PatternProviderLogicHost host;
    @Shadow(
        remap = false
    )
    @Final
    private IManagedGridNode mainNode;

    @Inject(
        method = {"updatePatterns"},
        at = {@At("RETURN")},
        remap = false,
        require = 1
    )
    private void wildcard$expandPatterns(CallbackInfo ci) {
        Level level = this.host.getBlockEntity().getLevel();
        if (level != null) {
            boolean changed = false;

            for (ItemStack stack : this.patternInventory) {
                if (stack.is((Item)WildcardItems.WILDCARD_PATTERN.get())) {
                    changed = true;
                    WildcardPatternLogic.decodePatterns(stack, level).forEach(details -> {
                        this.patterns.add(details);

                        for (IInput input : details.getInputs()) {
                            for (GenericStack candidate : input.getPossibleInputs()) {
                                this.patternInputs.add(candidate.what().dropSecondary());
                            }
                        }
                    });
                }
            }

            if (changed) {
                ICraftingProvider.requestUpdate(this.mainNode);
            }
        }
    }
}
