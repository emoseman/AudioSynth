package org.amoseman.audiosynth.oscillators;

import org.amoseman.audiosynth.StereoSignal;

public interface Oscillator {
    StereoSignal generate(double phase);

    Oscillator SINE = new Sine();
    Oscillator SQUARE = new Square();
    Oscillator SAW = new Saw();
}
