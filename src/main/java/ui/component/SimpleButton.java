package ui.component;

import ui.Theme;

import javax.swing.*;
import java.awt.*;

public class SimpleButton extends JButton {

    public SimpleButton(String label) {
        setPreferredSize(new Dimension(100, 98));
        setText(label);
        setForeground(Theme.TEXT_COLOR);
        setBackground(Theme.BACKGROUND_COLOR);
        setFont(this.getFont().deriveFont(18f));
    }
}
