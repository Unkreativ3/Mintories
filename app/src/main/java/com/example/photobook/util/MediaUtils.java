package com.example.photobook.util;

import java.util.Locale;

/**
 * Hilfsklasse für Medienformatierungen.
 */
public class MediaUtils {

    /**
     * Formatiert eine Laufzeit in Millisekunden in das String-Format MM:SS.
     */
    public static String formatDuration(long ms) {
        if (ms <= 0) return "0:00";
        long totalSecs = ms / 1000;
        long mins = totalSecs / 60;
        long secs = totalSecs % 60;
        return String.format(Locale.GERMANY, "%d:%02d", mins, secs);
    }
}
