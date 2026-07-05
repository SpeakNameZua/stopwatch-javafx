package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StopwatchModel {

    private static final long NANOS_IN_MILLI = 1_000_000L;

    private long accumulatedMillis;
    private long segmentStartNanos;
    private boolean running;
    private final List<Long> lapTimes = new ArrayList<>();

    public void start() {
        if (running) {
            return;
        }
        segmentStartNanos = System.nanoTime();
        running = true;
    }

    public void pause() {
        if (!running) {
            return;
        }
        accumulatedMillis += elapsedSinceSegmentStart();
        running = false;
    }

    public void reset() {
        accumulatedMillis = 0L;
        segmentStartNanos = 0L;
        running = false;
        lapTimes.clear();
    }

    public long recordLap() {
        long currentElapsed = getElapsedMillis();
        lapTimes.add(currentElapsed);
        return currentElapsed;
    }

    public long getElapsedMillis() {
        return accumulatedMillis + elapsedSinceSegmentStart();
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isAtZero() {
        return !running && accumulatedMillis == 0L;
    }

    public List<Long> getLapTimes() {
        return Collections.unmodifiableList(lapTimes);
    }

    // current segment elapsed
    private long elapsedSinceSegmentStart() {
        if (!running) {
            return 0L;
        }
        return (System.nanoTime() - segmentStartNanos) / NANOS_IN_MILLI;
    }
}
