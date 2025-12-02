package ui.logic;

import ui.component.ToggleButton;

@FunctionalInterface
public interface ToggleObserver {
    void onToggled(ToggleButton button);
}
