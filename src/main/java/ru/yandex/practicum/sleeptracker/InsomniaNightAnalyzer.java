package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public class InsomniaNightAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Бессонные ночи", 0L);
        }

        LocalDate firstNight = sessions.stream()
                .map(s -> s.getStart().toLocalDate())
                .min(LocalDate::compareTo)
                .orElseThrow();

        LocalDate lastNight = sessions.stream()
                .map(s -> s.getEnd().toLocalDate())
                .max(LocalDate::compareTo)
                .orElseThrow();

        long insomniaNights = Stream.iterate(
                        firstNight,
                        d -> !d.isAfter(lastNight),
                        d -> d.plusDays(1)
                )
                .filter(night -> {

                    LocalDateTime nightStart = night.atTime(0, 0);
                    LocalDateTime nightEnd = night.atTime(6, 0);

                    boolean slept = sessions.stream()
                            .anyMatch(session ->
                                    session.getStart().isBefore(nightEnd)
                                            && session.getEnd().isAfter(nightStart)
                            );

                    return !slept;
                })
                .count();

        return new SleepAnalysisResult("Бессонные ночи", insomniaNights);
    }
}