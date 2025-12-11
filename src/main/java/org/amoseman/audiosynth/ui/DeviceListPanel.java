package org.amoseman.audiosynth.ui;

import java.awt.*;
import javax.swing.*;
import org.amoseman.audiosynth.device.Device;
import org.amoseman.audiosynth.ui.device.AdditiveSynthDeviceCard;
import org.amoseman.audiosynth.ui.device.LowPassFilterDeviceCard;

public class DeviceListPanel extends JPanel {

    public DeviceListPanel() {
        setBorder(BorderFactory.createTitledBorder("Devices"));
        setPreferredSize(new Dimension(600, 140));
        setMinimumSize(new Dimension(600, 140));
        setLayout(new BorderLayout(5, 5));

        final JPanel wrapperPanel = new JPanel();
        wrapperPanel.setLayout(new BoxLayout(wrapperPanel, BoxLayout.X_AXIS));

        final JScrollPane scrollPane = new JScrollPane(wrapperPanel,
                                                       ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                                                       ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        wrapperPanel.add(new AdditiveSynthDeviceCard());
        wrapperPanel.add(new LowPassFilterDeviceCard());
        wrapperPanel.add(new AdditiveSynthDeviceCard());
        wrapperPanel.add(new LowPassFilterDeviceCard());
        wrapperPanel.add(new LowPassFilterDeviceCard());

    }

    public void addItem(Device device) {
//        switch (device) {
//            case LowPassFilter l -> scrollPane.add(l.getClass().newInstance());
//        }
    }
}
