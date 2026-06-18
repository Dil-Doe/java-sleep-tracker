package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class MaxDurationAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        long minutes = sessions.stream()
                .map(session -> Duration.between(session.getStart(), session.getEnd()))
                .max(Duration::compareTo)
                .orElse(Duration.ofMinutes(0))
                .toMinutes();

        return new SleepAnalysisResult("Максимальная длительность сна", minutes + " минут");
    }
}
