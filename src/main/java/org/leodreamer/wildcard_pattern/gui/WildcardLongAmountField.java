package org.leodreamer.wildcard_pattern.gui;

import com.lowdragmc.lowdraglib.gui.widget.TextFieldWidget;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class WildcardLongAmountField extends TextFieldWidget {
    public WildcardLongAmountField(int x, int y, int width, int height, Supplier<String> source, Consumer<String> change) {
        super(x, y, width, height, source, change);
        this.setNumbersOnly(1L, Long.MAX_VALUE);
        this.setMaxStringLength(19);
    }

    public boolean mouseWheelMove(double x, double y, double horizontal, double vertical) {
        if (this.isMouseOverElement(x, y) && this.isFocus() && vertical != 0.0) {
            long value = Long.parseLong(this.getCurrentString());
            if (vertical > 0.0) {
                if (value < Long.MAX_VALUE) {
                    value++;
                }
            } else if (value > 1L) {
                value--;
            }

            this.onTextChanged(Long.toString(value));
            return true;
        } else {
            return false;
        }
    }

    public boolean mouseDragged(double x, double y, int button, double deltaX, double deltaY) {
        return false;
    }
}
