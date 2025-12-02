package ui.logic;

import ui.component.ToggleButton;

import java.util.ArrayList;
import java.util.List;

public class ToggleNotifier {
    private final List<ToggleButton> buttons = new ArrayList<>();

    public void addObserver(ToggleButton button) {
        buttons.add(button);
    }

    public void notifyObservers(ToggleButton triggerButton) {
        for (ToggleButton button : buttons) {
            button.onToggled(triggerButton);
        }
    }
}
