package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class MaxDurationAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        Optional<Duration> max = sessions.stream()
                .map(session -> Duration.between(session.getStart(), session.getEnd()))
                .max(Duration::compareTo);

        long minutes = max
                .map(Duration::toMinutes)
                .orElse(0L);

        return new SleepAnalysisResult("Максимальная длительность сна", minutes + " минут");
    }
}
