package ui.panel;

import ui.logic.MapHandler;

import javax.swing.*;
import java.awt.*;

public class EastPanel extends JPanel {

    public EastPanel(MapHandler mapHandler) {
        setLayout(new BorderLayout());
        add(new MapPanel(mapHandler), BorderLayout.CENTER);
        add(new MapControlsPanel(mapHandler), BorderLayout.SOUTH);
    }
}
