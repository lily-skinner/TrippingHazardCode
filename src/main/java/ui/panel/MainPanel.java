package ui.panel;

import ui.Theme;
import ui.logic.MapHandler;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import java.awt.*;

public class MainPanel extends JPanel {

    public MainPanel(StatsPanel statsPanel, MovementControlsPanel movementControlsPanel, ToggleNotifier toggleNotifier, MapHandler mapHandler) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        add(new WestPanel(statsPanel, movementControlsPanel, toggleNotifier), BorderLayout.WEST);
        add(new EastPanel(mapHandler), BorderLayout.CENTER);
    }
}
