package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class AverageDurationAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        double average = sessions.stream()
                .mapToLong(session -> Duration.between(session.getStart(), session.getEnd()).toMinutes())
                .average()
                .orElse(0);

        return new SleepAnalysisResult("Средняя длительность сна", String.format("%.0f минут", average));
    }
}
