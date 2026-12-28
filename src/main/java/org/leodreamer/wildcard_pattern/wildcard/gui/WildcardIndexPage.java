package org.leodreamer.wildcard_pattern.wildcard.gui;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.TankWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;
import org.leodreamer.wildcard_pattern.gui.WildcardGuiTextures;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.lang.RegisterLanguage;
import org.leodreamer.wildcard_pattern.util.MathUtils;
import org.leodreamer.wildcard_pattern.wildcard.WildcardPatternLogic;

@DataGenScanned
public class WildcardIndexPage extends WidgetGroup {
    private final Supplier<ItemStack> edited;
    private final Level level;
    private final WidgetGroup inputGroup;
    private final WidgetGroup outputGroup;
    private List<IPatternDetails> patterns = List.of();
    private CustomData previousData;
    private int tick;
    private static final int PATTERN_CYCLE = 20;
    @RegisterLanguage("%d Patterns Available")
    static final String PATTERNS_AVAILABLE = "sftcore.item.wildcard_pattern.patterns_available";

    public WildcardIndexPage(Supplier<ItemStack> edited, Level level, int x, int y, int width, int height) {
        super(x, y, width, height);
        this.edited = edited;
        this.level = level;
        this.addWidget(
            new ImageWidget(
                2,
                2,
                width - 4,
                15,
                () -> new TextTexture(
                        Component.translatable("sftcore.item.wildcard_pattern.patterns_available", new Object[]{this.patterns.size()}).getString()
                    )
            )
        );
        this.inputGroup = new WidgetGroup(4, 20, 54, 36);
        this.outputGroup = new WidgetGroup(width - 58, 20, 54, 36);
        this.addWidget(this.inputGroup);
        this.addWidget(
            new Widget(width / 2 - 8, 32, 15, 10).setBackground(new IGuiTexture[]{WildcardGuiTextures.PROGRESS_BAR_ARROW.getSubTexture(0.0, 0.0, 1.0, 0.5)})
        );
        this.addWidget(this.outputGroup);
        this.refreshPatterns();
    }

    private void refreshPatterns() {
        ItemStack stack = this.edited.get();
        CustomData data = (CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (!data.equals(this.previousData)) {
            this.previousData = data;
            this.patterns = WildcardPatternLogic.on(stack, this.level.registryAccess()).generateAllPatterns(this.level).toList();
            this.tick = 0;
            this.displayPattern(this.patterns.isEmpty() ? null : this.patterns.getFirst());
        }
    }

    public void updateScreen() {
        super.updateScreen();
        if (++this.tick % 20 == 0) {
            this.refreshPatterns();
            this.displayPattern(this.patterns.isEmpty() ? null : this.patterns.get(this.tick / 20 % this.patterns.size()));
        }
    }

    private void displayPattern(@Nullable IPatternDetails pattern) {
        this.displayPatternSlots(
            this.inputGroup,
            pattern == null
                ? Stream.empty()
                : Arrays.stream(pattern.getInputs())
                    .map(
                        input -> new GenericStack(
                                input.getPossibleInputs()[0].what(), Math.multiplyExact(input.getPossibleInputs()[0].amount(), input.getMultiplier())
                            )
                    )
        );
        this.displayPatternSlots(this.outputGroup, pattern == null ? Stream.empty() : pattern.getOutputs().stream());
    }

    private void displayPatternSlots(WidgetGroup group, Stream<GenericStack> stacks) {
        group.clearAllWidgets();
        Iterator<GenericStack> iterator = stacks.iterator();

        for (int slot = 0; slot < 6; slot++) {
            int x = slot % 3 * 18;
            int y = slot / 3 * 18;
            group.addWidget(new Widget(x, y, 18, 18).setBackground(new IGuiTexture[]{WildcardGuiTextures.SLOT}));
            if (iterator.hasNext()) {
                GenericStack next = iterator.next();
                if (next.what() instanceof AEItemKey item) {
                    group.addWidget(
                        new ImageWidget(x + 1, y + 1, 16, 16, new ItemStackTexture(new ItemStack[]{item.toStack(MathUtils.saturatedCast(next.amount()))}))
                            .setHoverTooltips(new Component[]{item.getDisplayName(), Component.literal(Long.toString(next.amount()))})
                    );
                } else if (next.what() instanceof AEFluidKey fluid) {
                    FluidTank storage = new FluidTank(Integer.MAX_VALUE);
                    storage.setFluid(fluid.toStack(MathUtils.saturatedCast(next.amount())));
                    group.addWidget(
                        new TankWidget(storage, x, y, false, false)
                            .setClientSideWidget()
                            .setHoverTooltips(new Component[]{fluid.getDisplayName(), Component.literal(Long.toString(next.amount()))})
                    );
                }
            }
        }
    }
}
