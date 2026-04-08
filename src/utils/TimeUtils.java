package utils;

public class TimeUtils {
    public static String formatTime(double totalSeconds) {
        int totalS = (int) totalSeconds;
        int hours = totalS / 3600;
        int minutes = (totalS % 3600) / 60;
        int seconds = totalS % 60;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
