package org.leodreamer.wildcard_pattern.gui;

import com.lowdragmc.lowdraglib.gui.factory.UIFactory;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.leodreamer.wildcard_pattern.WildcardItems;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;

public final class WildcardUIFactory extends UIFactory<WildcardUIFactory.Holder> {
    public static final WildcardUIFactory INSTANCE = new WildcardUIFactory();

    private WildcardUIFactory() {
        super(ResourceLocation.fromNamespaceAndPath("wildcard_pattern", "editor"));
    }

    protected ModularUI createUITemplate(WildcardUIFactory.Holder holder, Player player) {
        return holder.createUI(player);
    }

    @OnlyIn(Dist.CLIENT)
    protected WildcardUIFactory.Holder readHolderFromSyncData(RegistryFriendlyByteBuf buffer) {
        return new WildcardUIFactory.Holder(Minecraft.getInstance().player, (InteractionHand)buffer.readEnum(InteractionHand.class));
    }

    protected void writeHolderToSyncData(RegistryFriendlyByteBuf buffer, WildcardUIFactory.Holder holder) {
        buffer.writeEnum(holder.hand);
    }

    public static final class Holder implements IUIHolder {
        private final Player player;
        private final InteractionHand hand;
        private final ItemStack edited;

        public Holder(Player player, InteractionHand hand) {
            this.player = player;
            this.hand = hand;
            this.edited = player.getItemInHand(hand);
        }

        public boolean isRemote() {
            return this.player.level().isClientSide;
        }

        public boolean isInvalid() {
            ItemStack current = this.player.getItemInHand(this.hand);
            return !current.is((Item)WildcardItems.WILDCARD_PATTERN.get()) || !this.isRemote() && current != this.edited;
        }

        public void markAsDirty() {
            this.player.getInventory().setChanged();
        }

        public ItemStack currentStack() {
            return this.isRemote() ? this.player.getItemInHand(this.hand) : this.edited;
        }

        public ModularUI createUI(Player player) {
            WildcardPatternLogic logic = WildcardPatternLogic.on(this.edited, player.level().registryAccess());
            return new ModularUI(198, 234, this, player)
                .background(new IGuiTexture[]{ResourceBorderTexture.BORDERED_BACKGROUND})
                .widget(new WildcardEditorWidget(logic, player, this));
        }
    }
}
