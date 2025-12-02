package ui.component;


import ui.Theme;
import ui.logic.ToggleNotifier;
import ui.logic.ToggleObserver;

import javax.swing.*;
import java.awt.*;

public class ToggleButton extends JButton implements ToggleObserver {

    private final ToggleNotifier toggleNotifier;

    private boolean toggled = false;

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

    public boolean isToggled() {
        return toggled;
    }

    public void toggle() {
        if (toggled) {
            setBackground(Theme.BACKGROUND_COLOR);
        } else {
            toggleNotifier.notifyObservers(this);
            setBackground(Theme.TOGGLED_COLOR);
        }
        toggled = !toggled;
    }

    @Override
    public void onToggled(ToggleButton button) {
        if (button != this && toggled) {
            setBackground(Theme.BACKGROUND_COLOR);
            toggled = !toggled;
        }
    }
}
