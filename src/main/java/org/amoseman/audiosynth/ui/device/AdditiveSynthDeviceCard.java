package org.amoseman.audiosynth.ui.device;

import javax.swing.*;
import org.amoseman.audiosynth.device.devices.AdditiveSynth;

public class AdditiveSynthDeviceCard extends DeviceCard {
    public AdditiveSynthDeviceCard() {
        super(AdditiveSynth.create());
    }

    @Override
    public String getTitle() {
        return "Additive Synth";
    }

    @Override
    public JPanel getContentPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Controls coming soon"));
        return panel;
    }
}
