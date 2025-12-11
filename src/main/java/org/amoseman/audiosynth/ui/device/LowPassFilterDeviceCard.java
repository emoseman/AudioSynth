package org.amoseman.audiosynth.ui.device;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.ChangeListener;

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
        gbc.weightx = 0.0;
        add(cutoffLabel, gbc);

        JSlider cutoffSlider = new JSlider(JSlider.HORIZONTAL, 0, 24000, 341);
        JLabel cutoffValue = new JLabel(formatHertz(cutoffSlider.getValue()));
        cutoffSlider.addChangeListener(changeLabel(cutoffValue, cutoffSlider, this::formatHertz));
        JPanel cutoffRow = new JPanel(new BorderLayout(5, 0));
        cutoffRow.add(cutoffSlider, BorderLayout.CENTER);
        cutoffRow.add(cutoffValue, BorderLayout.EAST);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        add(cutoffRow, gbc);

        // RC Slider?
        JLabel rcLabel = new JLabel("RC:");
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        add(rcLabel, gbc);

        JSlider rcSlider = new JSlider(JSlider.HORIZONTAL, 0, 1000, 500);
        JLabel rcValue = new JLabel(formatRc(rcSlider.getValue()));
        rcSlider.addChangeListener(changeLabel(rcValue, rcSlider, this::formatRc));
        JPanel rcRow = new JPanel(new BorderLayout(5, 0));
        rcRow.add(rcSlider, BorderLayout.CENTER);
        rcRow.add(rcValue, BorderLayout.EAST);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        add(rcRow, gbc);
    }

    private ChangeListener changeLabel(JLabel label, JSlider slider, java.util.function.IntFunction<String> formatter) {
        return e -> label.setText(formatter.apply(slider.getValue()));
    }

    private String formatHertz(int value) {
        return value + " Hz";
    }

    private String formatRc(int value) {
        return String.valueOf(value);
    }
}
