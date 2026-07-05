package util;

public final class TimeFormatter {

    private static final int MILLIS_IN_SECOND = 1000;
    private static final int SECONDS_IN_MINUTE = 60;
    private static final int MINUTES_IN_HOUR = 60;

    private TimeFormatter() {
        throw new AssertionError("Utility class");
    }

    // format HH:MM:SS.mmm
    public static String format(long elapsedMillis) {
        if (elapsedMillis < 0) {
            elapsedMillis = 0;
        }

        long millis = elapsedMillis % MILLIS_IN_SECOND;
        long totalSeconds = elapsedMillis / MILLIS_IN_SECOND;

        long seconds = totalSeconds % SECONDS_IN_MINUTE;
        long totalMinutes = totalSeconds / SECONDS_IN_MINUTE;

        long minutes = totalMinutes % MINUTES_IN_HOUR;
        long hours = totalMinutes / MINUTES_IN_HOUR;

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis);
    }
}
