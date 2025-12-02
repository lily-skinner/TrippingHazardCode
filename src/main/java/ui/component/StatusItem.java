package ui.component;

import ui.Theme;

import javax.swing.*;
import java.awt.*;

public class StatusItem extends JPanel {

    private final JLabel valueLabel;

    /**
     * A panel which holds a status item corresponding to the theme of the program. This status item comprises a bullet point, the name of the status item, and the corresponding value,
     * all of which are displayed on the same line. They are displayed in the following format: • Name: value
     * @param name The name of the status item to be displayed in front of the value
     * @param value The value of the status item to be displayed behind the name
     */
    public StatusItem(String name, String value) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 3));
        setBackground(Theme.BACKGROUND_COLOR);

        JLabel bulletLabel = new JLabel("•");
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

    /**
     * Allows updating the value of the status item
     * @param value The value to which the current one should be updated
     */
    public void updateValue(String value){
        valueLabel.setText(value);
    }
}
