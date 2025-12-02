package ui.component;

import ui.Theme;

import javax.swing.*;
import java.awt.*;

public class StatusItem extends JPanel {

    private final JLabel bulletLabel = new JLabel("•");
    private final JLabel valueLabel;

    public StatusItem(String name, String value) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 3));
        setBackground(Theme.BACKGROUND_COLOR);

        JLabel nameLabel = new JLabel(name + ": ");
        valueLabel = new JLabel(String.valueOf(value));

        bulletLabel.setForeground(Theme.TEXT_COLOR);
        nameLabel.setForeground(Theme.TEXT_COLOR);
        valueLabel.setForeground(Theme.TEXT_COLOR);
        bulletLabel.setFont(bulletLabel.getFont().deriveFont(13f));
        nameLabel.setFont(nameLabel.getFont().deriveFont(13f));
        valueLabel.setFont(valueLabel.getFont().deriveFont(13f));

        add(bulletLabel);
        add(nameLabel);
        add(valueLabel);
    }

    public void updateValue(String value){
        valueLabel.setText(value);
    }
}
