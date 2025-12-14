package org.amoseman.audiosynth.device;

public class DeviceFactory {
    private DeviceFactory() {}

    public static Device create(Class<? extends Device> c) {
        return create(c);
    }
}
