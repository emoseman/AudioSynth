package org.amoseman.audiosynth.ui.device;

import java.awt.*;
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
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 0);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        addRow(panel, gbc, 0, "Pitch", new JComboBox<>(new String[] { "-12", "-7", "-5", "0", "+5", "+7", "+12" }));
        addRow(panel, gbc, 1, "Amplitude", new JComboBox<>(new String[] { "0.25", "0.5", "0.75", "1.0" }));
        addRow(panel, gbc, 2, "Panning", new JComboBox<>(new String[] { "Left", "Center", "Right" }));
        addRow(panel, gbc, 3, "Randomization", new JComboBox<>(new String[] { "None", "Light", "Medium", "Heavy" }));

        // Spacer to push content to the top if there is extra vertical space
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        panel.add(Box.createVerticalGlue(), gbc);

        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints base, int row, String labelText, JComboBox<String> comboBox) {
        GridBagConstraints gbc = (GridBagConstraints) base.clone();
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(new JLabel(labelText + ":"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(comboBox, gbc);
    }
}
