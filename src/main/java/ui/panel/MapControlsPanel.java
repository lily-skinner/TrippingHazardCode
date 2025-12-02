package ui.panel;

import ui.Theme;
import ui.component.SimpleButton;
import ui.logic.MapHandler;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class MapControlsPanel extends JPanel {

    private final double tuningValue = .01;

    public MapControlsPanel(MapHandler mapHandler) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND_COLOR);

        JPanel innerPanel = new JPanel(new GridLayout(1,2));
        SimpleButton decreaseAngleButton = new SimpleButton("-");
        SimpleButton increaseAngleButton = new SimpleButton("+");
        decreaseAngleButton.addActionListener(e -> {
            mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() - tuningValue);
        });
        decreaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS*2, 0, Theme.BORDER_THICKNESS, Theme.BORDER_COLOR));
        increaseAngleButton.addActionListener(e -> {
            mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() + tuningValue);
        });
        increaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS, 0, Theme.BORDER_THICKNESS*2, Theme.BORDER_COLOR));
        innerPanel.add(decreaseAngleButton);
        innerPanel.add(increaseAngleButton);

        Dimension d = innerPanel.getPreferredSize();
        innerPanel.setMinimumSize(d);
        innerPanel.setPreferredSize(d);
        innerPanel.setMaximumSize(d);


        add(innerPanel);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
    }
}
