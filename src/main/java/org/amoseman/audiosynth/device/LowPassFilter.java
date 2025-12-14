package org.amoseman.audiosynth.device;

import org.amoseman.audiosynth.StereoSignal;
import org.amoseman.audiosynth.TimeData;

public class LowPassFilter
    extends Mixer {
    private StereoSignal previous;
    private final double cutoff;
    private final double rc;

    public LowPassFilter(double cutoff) {
        this.cutoff = cutoff;
        this.rc = 1.0 / (cutoff * 2.0 * Math.PI);
        this.previous = StereoSignal.zero();
    }

    public static LowPassFilter create(double cutoff) {
        return new LowPassFilter(cutoff);
    }

    @Override
    public String getName() {
        return "LowPassFilter";
    }

    @Override
    public LowPassFilter connectDevice(double amplitude, Device device) {
        return (LowPassFilter) super.connectDevice(amplitude, device);
    }

    @Override
    public StereoSignal process(TimeData timeData) {
        double a = timeData.deltaTime / (rc + timeData.deltaTime);

        propogateNotes(notes);
        StereoSignal x = sumDeviceSignals(timeData);
        StereoSignal y = x.copy().scale(a).add(previous.copy().scale(1.0 - a));
        previous = y;
        return y;
    }
}
