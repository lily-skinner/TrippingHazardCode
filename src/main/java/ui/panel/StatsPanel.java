package ui.panel;

import data.model.Status;
import ui.Theme;
import ui.component.StatusItem;

import javax.swing.*;
import java.awt.*;

public class StatsPanel extends JPanel {

    private final StatusItem rightIr = new StatusItem("Right IR Sensor", "_");
    private final StatusItem leftIr = new StatusItem("Left IR Sensor", "_");
    private final StatusItem sonarDistance = new StatusItem("Sonar distance", "_");

    public StatsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND_COLOR);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JLabel title = new JLabel("Stats:");
        title.setFont(title.getFont().deriveFont(16f));
        title.setForeground(Theme.TEXT_COLOR);
        titlePanel.setBackground(Theme.BACKGROUND_COLOR);
        titlePanel.add(title);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, titlePanel.getPreferredSize().height));
        add(titlePanel);

        add(rightIr);
        rightIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, rightIr.getPreferredSize().height));
        add(leftIr);
        leftIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, leftIr.getPreferredSize().height));
        add(sonarDistance);
        sonarDistance.setMaximumSize(new Dimension(Integer.MAX_VALUE, sonarDistance.getPreferredSize().height));
        sonarDistance.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    }

    public void updateStats(Status status) {
        rightIr.updateValue(String.valueOf(status.irRightAnalog()));
        leftIr.updateValue(String.valueOf(status.irLeftAnalog()));
        sonarDistance.updateValue(String.valueOf(status.sonarDistance()));
    }
}
