package org.amoseman.audiosynth.ui;

import java.awt.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import javax.swing.*;
import org.amoseman.audiosynth.AudioEngine;
import org.amoseman.audiosynth.device.devices.AdditiveSynth;
import org.amoseman.audiosynth.device.devices.LowPassFilter;
import org.amoseman.audiosynth.device.devices.Reverb;
import org.amoseman.audiosynth.device.devices.Sequencer;
import org.amoseman.audiosynth.oscillators.Oscillator;

/**
 * Main UI for the Audio Synthesizer application.
 */
public class AudioSynthUI
    extends JFrame {

    private static final ScheduledExecutorService THREAD_POOL = Executors.newSingleThreadScheduledExecutor();

    public AudioSynthUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        buildUi();
    }

    private void buildUi() {
        setSize(800, 600);
        setPreferredSize(new Dimension(800, 600));
        setMinimumSize(new Dimension(800, 600));

        // Top JPanel
        JPanel topPanel = new JPanel();
        topPanel.setBorder(BorderFactory.createTitledBorder("Controls"));
        add(topPanel);

        // Use GridLayout
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Control panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        add(new ControlPanel(), gbc);

        // Device list panel
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        add(new DeviceListPanel(), gbc);

        // AudioEngine setup
        AudioEngine audioEngine = AudioEngine.getInstance();
        audioEngine.setBeatsPerMinute(65);

        // Visualizer setup
        Visualizer visualizer = new Visualizer(this, audioEngine.getBufferLength() / 2);
        audioEngine.setAudioProcessorListener(visualizer);

        // Visualizer panel
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.gridheight = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        add(visualizer, gbc);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        AdditiveSynth additiveSynth = AdditiveSynth
            .create()
            .addOscillator(Oscillator.SAW, 2.01, 0.1, 0.1, 1.0)
            .addOscillator(Oscillator.SAW, 1.99, 0.1, -0.1, 1.0)
            .addOscillator(Oscillator.SAW, 1.0, 0.1, 0.0, 1.0)
            .addOscillator(Oscillator.SQUARE, 0.5, 0.1, 0.0, 0.0)
            .addOscillator(Oscillator.SINE, 1.0, 0.1, 0.0, 0.0)
            .addOscillator(Oscillator.SINE, 0.25, 0.1, 0.0, 0.0);

        LowPassFilter lowPassFilter = LowPassFilter.create(1000).connectDevice(1.0, additiveSynth);

        Reverb reverb = Reverb.create(1024 * 96, 3, 1.0).connectDevice(1.0, lowPassFilter);
        Sequencer sequencer =
            Sequencer.create()
                     .connectDevice(1.0, reverb)
                     .addNotes(audioEngine.note(30, 1.0))
                     .addNotes(audioEngine.note(34, 1.0))
                     .addNotes(audioEngine.note(37, 1.0))
                     .addNotes(audioEngine.note(38, 1.0));
        audioEngine.addDevice(sequencer);

        audioEngine.addAudioEngineListener(visualizer);

        audioEngine.start();

//        // Not sure if this is the best way to schedule the audio processing and
//        // visualization updates, but this will help make the UI more responsive.
//        THREAD_POOL.scheduleAtFixedRate(() -> {
//            audioEngine.step(sequencer.process(audioEngine.timeData()));
//            visualizer.repaint();
//        }, 1000, 10, MICROSECONDS);
    }
}
