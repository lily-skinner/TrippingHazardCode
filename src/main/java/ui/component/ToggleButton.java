package ui.component;


import ui.Theme;
import ui.logic.ToggleNotifier;
import ui.logic.ToggleObserver;

import javax.swing.*;
import java.awt.*;

public class ToggleButton extends JButton implements ToggleObserver {

    private final ToggleNotifier toggleNotifier;

    private boolean toggled = false;

    /**
     * A button corresponding to the theme of the program which can be toggled between an enabled state and a disabled state.
     * Implements the ToggleObserver interface.
     * @param label Text to be displayed inside the button
     * @param toggleNotifier A toggle notifier to which the button will add itself in order to prevent multiple toggles
     *                       from being in the enabled state
     */
    public ToggleButton(String label, ToggleNotifier toggleNotifier) {
        this.toggleNotifier = toggleNotifier;
        toggleNotifier.addObserver(this);

        setPreferredSize(new Dimension(100, 100));
        setText(label);
        setFont(this.getFont().deriveFont(18f));
        setForeground(Theme.TEXT_COLOR);
        setBackground(Theme.BACKGROUND_COLOR);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
    }

    /**
     * Check if the button is in the enabled state
     * @return True if in the enabled state
     */
    public boolean isToggled() {
        return toggled;
    }

    /**
     * Toggles the button between the enabled and disabled state.
     * If it is initially in the disabled state, it will be set to the enabled state, and vice versa.
     */
    public void toggle() {
        if (toggled) {
            setBackground(Theme.BACKGROUND_COLOR);
        } else {
            toggleNotifier.notifyObservers(this);
            setBackground(Theme.TOGGLED_COLOR);
        }
        toggled = !toggled;
    }

    /**
     * If a toggle other itself is set into the enabled state, ensures that it sets itself into the disabled state
     * to prevent multiple toggles from being in the enabled state.
     * @param button The button which was set to the enabled state
     */
    @Override
    public void onToggled(ToggleButton button) {
        if (button != this && toggled) {
            setBackground(Theme.BACKGROUND_COLOR);
            toggled = !toggled;
        }
    }
}
