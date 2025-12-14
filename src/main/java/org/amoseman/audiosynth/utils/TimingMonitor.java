package org.amoseman.audiosynth.utils;

import java.util.concurrent.TimeUnit;

/**
 * Lightweight scheduler timing monitor that records inter-run deltas and execution durations
 * and periodically reports summary stats to stdout.
 */
public class TimingMonitor {
    private final long windowNanos;
    private final int sampleEvery;
    private long runCounter = 0L;

    private long lastRunNano = -1L;
    private long windowStartNano = -1L;

    private long minDeltaNano = Long.MAX_VALUE;
    private long maxDeltaNano = Long.MIN_VALUE;
    private long sumDeltaNano = 0L;
    private long deltaCount = 0L;

    private long minExecNano = Long.MAX_VALUE;
    private long maxExecNano = Long.MIN_VALUE;
    private long sumExecNano = 0L;
    private long execCount = 0L;

    private static final long SKIP_STATS = 20;
    private long skipped = 0L;

    public TimingMonitor(long windowDuration, TimeUnit unit) {
        this(windowDuration, unit, 1);
    }

    /**
     * @param sampleEvery collect one sample every N runs (>=1)
     */
    public TimingMonitor(long windowDuration, TimeUnit unit, int sampleEvery) {
        this.windowNanos = unit.toNanos(windowDuration);
        this.sampleEvery = Math.max(1, sampleEvery);
    }

    /**
     * Call at the start of a scheduled run; returns the timestamp to pass to {@link #onRunEnd(long)}.
     */
    public long onRunStart() {
        runCounter++;
        if (!shouldSample()) {
            return -1L;
        }
        long now = System.nanoTime();
        if (windowStartNano < 0) {
            windowStartNano = now;
        }
        if (lastRunNano >= 0) {
            long delta = now - lastRunNano;
            minDeltaNano = Math.min(minDeltaNano, delta);
            maxDeltaNano = Math.max(maxDeltaNano, delta);
            sumDeltaNano += delta;
            deltaCount++;
        }
        lastRunNano = now;
        return now;
    }

    /**
     * Call at the end of a scheduled run, passing the start timestamp returned from {@link #onRunStart()}.
     */
    public void onRunEnd(long runStartNano) {
        if (runStartNano < 0) {
            return;
        }
        long end = System.nanoTime();
        long duration = Math.max(0, end - runStartNano);
        minExecNano = Math.min(minExecNano, duration);
        maxExecNano = Math.max(maxExecNano, duration);
        sumExecNano += duration;
        execCount++;
        maybeReport(end);
    }

    private void maybeReport(long now) {
        if (windowStartNano < 0 || now - windowStartNano < windowNanos) {
            return;
        }
        if (deltaCount == 0 && execCount == 0) {
            windowStartNano = now;
            return;
        }

        if (skipped < SKIP_STATS) {
            skipped++;
            resetWindow(now);
            return;
        }

        double avgDeltaMs = deltaCount == 0 ? 0.0 : sumDeltaNano / (double) deltaCount / 1_000_000.0;
        double minDeltaMs = deltaCount == 0 ? 0.0 : minDeltaNano / 1_000_000.0;
        double maxDeltaMs = deltaCount == 0 ? 0.0 : maxDeltaNano / 1_000_000.0;

        double avgExecMs = execCount == 0 ? 0.0 : sumExecNano / (double) execCount / 1_000_000.0;
        double minExecMs = execCount == 0 ? 0.0 : minExecNano / 1_000_000.0;
        double maxExecMs = execCount == 0 ? 0.0 : maxExecNano / 1_000_000.0;

        System.out.printf(
            "AudioEngine schedule delta avg: %.3f ms | best: %.3f ms | worst: %.3f ms | execution avg: %.3f ms | best: %.3f ms | worst: %.3f ms%n",
            avgDeltaMs,
            minDeltaMs,
            maxDeltaMs,
            avgExecMs,
            minExecMs,
            maxExecMs);

        resetWindow(now);
    }

    private boolean shouldSample() {
        return sampleEvery == 1 || (runCounter % sampleEvery) == 0;
    }

    private void resetWindow(long now) {
        windowStartNano = now;
        minDeltaNano = Long.MAX_VALUE;
        maxDeltaNano = Long.MIN_VALUE;
        sumDeltaNano = 0L;
        deltaCount = 0L;
        minExecNano = Long.MAX_VALUE;
        maxExecNano = Long.MIN_VALUE;
        sumExecNano = 0L;
        execCount = 0L;
    }
}
