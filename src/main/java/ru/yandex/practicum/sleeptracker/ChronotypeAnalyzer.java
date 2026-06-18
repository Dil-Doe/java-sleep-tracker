package ru.yandex.practicum.sleeptracker;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChronotypeAnalyzer implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final LocalTime OWL_START = LocalTime.of(23, 0);
    private static final LocalTime OWL_END = LocalTime.of(9, 0);

    private static final LocalTime LARK_START = LocalTime.of(22, 0);
    private static final LocalTime LARK_END = LocalTime.of(7, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        Map<Chronotype, Long> stats = sessions.stream()
                .map(this::classify)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ));

        Chronotype result = stats.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Chronotype.DOVE);

        return new SleepAnalysisResult("Хронотип пользователя", result);
    }

    private Chronotype classify(SleepingSession session) {

        LocalTime start = session.getStart().toLocalTime();
        LocalTime end = session.getEnd().toLocalTime();

        boolean owl = !start.isBefore(OWL_START) && !end.isBefore(OWL_END);
        boolean lark = start.isBefore(LARK_START) && end.isBefore(LARK_END);

        if (owl) return Chronotype.OWL;
        if (lark) return Chronotype.LARK;
        return Chronotype.DOVE;
    }
}