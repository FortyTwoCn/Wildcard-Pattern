package org.leodreamer.wildcard_pattern.wildcard.gui;

import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import org.leodreamer.wildcard_pattern.lang.DataGenScanned;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardComponentUI;

@DataGenScanned
public class WildcardComponentListGroup<L extends IWildcardComponentUI> extends WidgetGroup {
    private final ArrayList<L> components;
    private static final int LINE_HEIGHT = 25;
    private static final int MAX_COMPONENTS = 6;
    private BiConsumer<Integer, WidgetGroup> lineStyle = null;

    public WildcardComponentListGroup(List<L> components, int x, int y, int width) {
        super(x, y, width, 0);
        this.components = components.size() < 6 ? new ArrayList<>(components) : new ArrayList<>(components.subList(0, 6));
        this.onComponentsChanged();
    }

    public void setLineStyle(BiConsumer<Integer, WidgetGroup> lineStyle) {
        this.commitCurrentEditors();
        this.lineStyle = lineStyle;
        this.onComponentsChanged();
    }

    public void addComponent(L component) {
        if (this.components.size() < 6) {
            this.commitCurrentEditors();
            this.components.add(component);
            this.onComponentsChanged();
        }
    }

    public void removeComponent(int index) {
        if (index >= 0 && index < this.components.size()) {
            this.commitCurrentEditors();
            this.components.remove(index);
            this.onComponentsChanged();
        }
    }

    private void onComponentsChanged() {
        int len = this.components.size();
        this.setSizeHeight(10 + len * 25);
        this.clearAllWidgets();

        for (int i = 0; i < len; i++) {
            L component = this.components.get(i);
            WidgetGroup lineGroup = new WidgetGroup(0, 3 + i * 25, 156, 25);
            if (this.lineStyle != null) {
                this.lineStyle.accept(i, lineGroup);
            }

            component.createUILine(lineGroup);
            this.addWidget(lineGroup);
        }
    }

    private void commitCurrentEditors() {
        this.components.forEach(IWildcardComponentUI::onSave);
    }

    public ArrayList<L> getComponents() {
        return this.components;
    }
}
