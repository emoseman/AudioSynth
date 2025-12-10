package org.amoseman.audiosynth.ui;

import java.awt.*;
import javax.swing.*;

public class DeviceListPanel extends JPanel {
    public DeviceListPanel() {
        setBorder(BorderFactory.createTitledBorder("Devices"));

        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        JScrollPane scrollPane = new JScrollPane();
//        scrollPane.setViewportView(this);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        add(scrollPane, BorderLayout.CENTER);
    }

    public void addItem() {

    }
}
