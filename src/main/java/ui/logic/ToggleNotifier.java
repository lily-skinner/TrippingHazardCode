package ui.logic;

import ui.component.ToggleButton;

import java.util.ArrayList;
import java.util.List;

public class ToggleNotifier {
    private final List<ToggleButton> buttons = new ArrayList<>();

    /**
     * Adds a ToggleButton to the list of registered observers
     * @param button ToggleButton to add
     */
    public void addObserver(ToggleButton button) {
        buttons.add(button);
    }

    /**
     * Notify registered observers of a ToggleButton which was set into the enabled state
     * @param triggerButton Button which was set into the enabled state
     */
    public void notifyObservers(ToggleButton triggerButton) {
        for (ToggleButton button : buttons) {
            button.onToggled(triggerButton);
        }
    }
}
