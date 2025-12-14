package org.amoseman.audiosynth;

import org.amoseman.audiosynth.device.Device;
import org.amoseman.audiosynth.utils.TimingMonitor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AudioEngine {

    private static final int SAMPLE_RATE = 48_000;
    private static final int FIXED_RATE_NANOS = Math.round((float)1_000_000_000 / (float)SAMPLE_RATE);

    private final ProcessingFormat format = new ProcessingFormat(SAMPLE_RATE, 96 * 2, 2);//96, 2);
    private final AudioProcessor processor = new AudioProcessor(format);

    private final TimingMonitor timingMonitor = new TimingMonitor(10, TimeUnit.SECONDS, 5);

    private double beatsPerMinute;
    private double beatsPerSecond;
    private double secondsPerBeat;

    private double time = 0.0;
    private int beat = 0;

    // Not sure if multiple devices are needed, or if the intent is to have a single root device.
    private final ArrayList<Device> devices = new ArrayList<>();

    private final List<AudioEngineListener> audioEngineListeners = new ArrayList<>();

    // Singleton instance
    private static final AudioEngine INSTANCE = new AudioEngine();

    private AudioEngine() { }

    public static AudioEngine getInstance() {
        return INSTANCE;
    }

    /**
     * Start the processing thread with a fixed rate equal to the sampling rate
     */
    public void start() {
        Thread worker = new Thread(() -> {
            long next = System.nanoTime();
            while (true) {
                long now = System.nanoTime();
                long waitNanos = next - now;
                if (waitNanos > 0) {
                    Thread.onSpinWait();
                    continue;
                }

                long execStart = timingMonitor.onRunStart();
                for (Device device : devices) {
                    step(device.process(timeData()));
                }
                audioEngineListeners.forEach(AudioEngineListener::update);
                timingMonitor.onRunEnd(execStart);

                // schedule next tick; if we fell behind, catch up from current time
                next += FIXED_RATE_NANOS;
                if (next < System.nanoTime() - FIXED_RATE_NANOS) {
                    next = System.nanoTime() + FIXED_RATE_NANOS;
                }
            }
        }, "audio-engine-loop");
        worker.setDaemon(true);
        worker.start();
    }

    public void addDevice(Device device) {
        devices.add(device);
    }

    public void addAudioEngineListener(AudioEngineListener listener) {
        audioEngineListeners.add(listener);
    }

    public NoteData note(int index, double amplitude) {
        return NoteData.create(Note.get(index), amplitude);
    }

    public TimeData timeData() {
        return TimeData.create(time, beat, format.deltaTime / format.buffersPerSecond);
    }

    public void setBeatsPerMinute(double bpm) {
        beatsPerMinute = bpm;
        beatsPerSecond = beatsPerMinute / 60;
        secondsPerBeat = 1.0 / beatsPerSecond;
    }

    public void setAudioProcessorListener(AudioProcessorListener listener) {
        processor.setListener(listener);
    }

    /**
     * Each invocation of step represents 1 beat.
     */
    public void step(StereoSignal signal) {
        processor.process(signal);
        time += format.deltaTime / format.buffersPerSecond;
        beat = (int) (time / secondsPerBeat);
    }

    public int getBufferLength() {
        return processor.getBufferLength();
    }
}
