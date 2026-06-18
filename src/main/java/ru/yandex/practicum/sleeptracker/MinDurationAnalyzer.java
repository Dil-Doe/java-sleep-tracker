package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class MinDurationAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        Optional<Duration> min = sessions.stream()
                .map(session -> Duration.between(session.getStart(), session.getEnd()))
                .min(Duration::compareTo);

        long minutes = min
                .map(Duration::toMinutes)
                .orElse(0L);

        return new SleepAnalysisResult("Минимальная длительность сна", minutes + " минут");
    }
}
