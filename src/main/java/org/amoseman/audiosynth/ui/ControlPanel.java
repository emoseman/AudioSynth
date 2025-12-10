package org.amoseman.audiosynth.ui;

import java.awt.*;
import javax.swing.*;

public class ControlPanel
    extends JPanel {

    public ControlPanel() {
        setBorder(BorderFactory.createTitledBorder("Controls"));

        // Use GridLayout
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Add components to the control panel here
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 2;

        // Device Selector
        String[] labels = { "Button 1", "Button 2", "Button 3", "Button 4" };
        JComboBox<String> deviceOptions = new JComboBox<>(labels);
        add(deviceOptions, gbc);

        // Add button
        gbc.gridy = 0;
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JButton addButton = new JButton("Add Device");
        add(addButton, gbc);


    }
}
