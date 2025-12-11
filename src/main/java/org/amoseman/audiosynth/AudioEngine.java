package org.amoseman.audiosynth;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import static java.util.concurrent.TimeUnit.MICROSECONDS;
import org.amoseman.audiosynth.device.Device;

public class AudioEngine {
    private final ProcessingFormat format = new ProcessingFormat(48000, 96 * 2, 2);//96, 2);
    private final AudioProcessor processor = new AudioProcessor(format);

    private static final ScheduledExecutorService THREAD_POOL = Executors.newSingleThreadScheduledExecutor();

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

    public void start() {
        // Not sure if this is the best way to schedule the audio processing and
        // visualization updates, but this will help make the UI more responsive.
        THREAD_POOL.scheduleAtFixedRate(() -> {
            for (Device device : devices) {
                step(device.process(timeData()));
            }
            audioEngineListeners.forEach(AudioEngineListener::update);
        }, 1000, 10, MICROSECONDS);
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
