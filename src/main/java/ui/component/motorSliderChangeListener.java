package ui.component;

import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;

import data.RobotController;

public class motorSliderChangeListener {
    public void stateChanged(ChangeEvent e) {
        JSlider slider = (JSlider)e.getSource();
        RobotController robotController = new RobotController();
        
    }
}
