package ui.panel;

import ui.logic.ToggleNotifier;

import javax.swing.*;
import java.awt.*;

public class WestPanel extends JPanel {

    public WestPanel(StatsPanel statsPanel, MovementControlsPanel movementControlsPanel, ToggleNotifier toggleNotifier) {

        setLayout(new BorderLayout());
        add(statsPanel, BorderLayout.CENTER);
        add(new ControlsPanel(statsPanel, movementControlsPanel, toggleNotifier), BorderLayout.SOUTH);

    }
}
