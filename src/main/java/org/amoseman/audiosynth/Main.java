package org.amoseman.audiosynth;

import javax.swing.*;
import org.amoseman.audiosynth.ui.AudioSynthUI;

public class Main {
    public static void main(String... args) {
        SwingUtilities.invokeLater(AudioSynthUI::new);
    }
}
