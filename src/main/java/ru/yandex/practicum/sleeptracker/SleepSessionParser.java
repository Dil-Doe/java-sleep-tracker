package ru.yandex.practicum.sleeptracker;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SleepSessionParser {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    public static SleepingSession parse(String line) {

        try {
            String[] parts = line.split(";");

            LocalDateTime start = LocalDateTime.parse(parts[0], formatter);
            LocalDateTime end = LocalDateTime.parse(parts[1], formatter);

            if (end.isBefore(start)) {
                end = end.plusDays(1);
            }

            SleepQuality quality = SleepQuality.valueOf(parts[2]);

            return new SleepingSession(start, end, quality);

        } catch (Exception e) {
            return null;
        }
    }
}
