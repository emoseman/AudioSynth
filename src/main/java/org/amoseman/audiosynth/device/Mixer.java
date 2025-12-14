package org.amoseman.audiosynth.device;

import org.amoseman.audiosynth.StereoSignal;
import org.amoseman.audiosynth.TimeData;

public abstract class Mixer
    extends Device {
    @Override
    public StereoSignal process(TimeData timeData) {
        return sumDeviceSignals(timeData);
    }

    public StereoSignal sumDeviceSignals(TimeData timeData) {
        StereoSignal signal = StereoSignal.zero();
        for (int i = 0; i < inputDevices.size(); i++) {
            signal.add(inputDevices.get(i).process(timeData).scale(inputAmplitudes.get(i)));
        }
        return signal;
    }
}
