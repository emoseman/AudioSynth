package org.amoseman.audiosynth.ui.device;

import java.awt.*;
import javax.swing.*;

public class LowPassFilterDeviceCard
    extends JPanel {

    public LowPassFilterDeviceCard() {
        super();
        setBorder(BorderFactory.createTitledBorder("Low Pass Filter Device"));

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Cutoff frequency slider
        JLabel cutoffLabel = new JLabel("Cutoff Frequency:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        add(cutoffLabel, gbc);

        JSlider cutoffSlider = new JSlider(JSlider.HORIZONTAL, 341, 0, 24000);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        add(cutoffSlider, gbc);

        // RC Slider?
        JLabel rcLabel = new JLabel("RC:");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        add(rcLabel, gbc);

        JSlider rcSlider = new JSlider(JSlider.HORIZONTAL, 1000, 0, 0);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        add(rcSlider, gbc);
    }
}
