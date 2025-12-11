package org.amoseman.audiosynth.ui;

import java.awt.*;
import javax.swing.*;

public class ControlPanel
    extends JPanel {

    public ControlPanel() {
        setBorder(BorderFactory.createTitledBorder("Controls"));
        setMaximumSize(new Dimension(800, 200));
        setPreferredSize(new Dimension(800, 200));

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
        String[] labels = { "Additive Synth", "Low Pass Filter", "Reverb", "Sequencer" };
        JComboBox<String> deviceOptions = new JComboBox<>(labels);
        add(deviceOptions, gbc);

        // Add button
        gbc.gridy = 0;
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        JButton addButton = new JButton("Add Device");
        // Create a new device based on selection
        addButton.addActionListener(event -> {
            String selectedDevice = (String) deviceOptions.getSelectedItem();
            System.out.println("Adding device: " + selectedDevice);

            // Logic to add the selected device to the audio engine would go here

        });
        add(addButton, gbc);

    }
}
