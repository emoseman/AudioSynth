package org.amoseman.audiosynth.ui.device;

import java.awt.*;
import javax.swing.*;
import org.amoseman.audiosynth.device.Device;
import org.amoseman.audiosynth.ui.RoundedBorder;

public abstract class DeviceCard
    extends JPanel {

    protected final Device device;
    private static final Dimension size = new Dimension(100, 150);

    public DeviceCard(final Device device) {
        this.device = device;
        setBorder(new RoundedBorder(10, Color.BLUE, 3));
        setPreferredSize(size);
        setMinimumSize(size);
        setBackground(Color.LIGHT_GRAY);
        setVisible(true);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = getContentPanel();
        contentPanel.setOpaque(false);
        add(contentPanel, BorderLayout.CENTER);

        unConnect();
    }

    @Override
    public Dimension getPreferredSize() {
        return size;
    }

    @Override
    public Dimension getMinimumSize() {
        return size;
    }

    @Override
    public Dimension getMaximumSize() {
        return size;
    }

    /**
     * Apply visual indication that the device is connected.
     */
    public void connect() {
        setBorder(new RoundedBorder(10, Color.BLUE, 3));
    }

    /**
     * Apply visual indication that the device is connected.
     */
    public void unConnect() {
        setBorder(new RoundedBorder(10, Color.GRAY, 3));
    }

    /**
     * Display name for the device card.
     * @return
     */
    public abstract String getTitle();

    public abstract JPanel getContentPanel();
}
