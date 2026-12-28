package org.leodreamer.wildcard_pattern;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.leodreamer.wildcard_pattern.gui.WildcardUIFactory;

public final class WildcardPatternBehavior implements IInteractionItem {
    public InteractionResultHolder<ItemStack> use(ItemStack stack, Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            WildcardUIFactory.INSTANCE.openUI(new WildcardUIFactory.Holder(player, hand), serverPlayer);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
