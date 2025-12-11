package org.amoseman.audiosynth.ui.device;

import java.awt.*;
import javax.swing.*;
import org.amoseman.audiosynth.device.Device;
import org.amoseman.audiosynth.ui.RoundedBorder;

public abstract class DeviceCard
    extends JPanel {

    protected final Device device;
    private static final Dimension size = new Dimension(180, 180);

    public DeviceCard(final Device device) {
        this.device = device;
        setBorder(new RoundedBorder(10, Color.BLUE, 3));
        setPreferredSize(size);
        setMinimumSize(size);
        setBackground(Color.LIGHT_GRAY);
        setOpaque(true);
        setVisible(true);
        setLayout(new BorderLayout(0, 4));

        JLabel titleLabel = new JLabel(getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));
        add(titleLabel, BorderLayout.NORTH);

        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.setOpaque(false);
        JPanel contentPanel = getContentPanel();
        contentPanel.setOpaque(false);
        contentContainer.add(contentPanel, BorderLayout.CENTER);
        add(contentContainer, BorderLayout.CENTER);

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
     */
    public abstract String getTitle();

    public abstract JPanel getContentPanel();
}
