package ru.yandex.practicum.sleeptracker;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class SleepTrackerApp {

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Не указан путь к файлу");
            return;
        }

        Path path = Path.of(args[0]);

        try (var reader = Files.newBufferedReader(path)) {

            List<SleepingSession> sessions = reader.lines()
                    .map(SleepSessionParser::parse)
                    .filter(Objects::nonNull)
                    .toList();

            List<Function<List<SleepingSession>, SleepAnalysisResult>> analyzers = List.of(
                    new SessionCountAnalyzer(),
                    new MinDurationAnalyzer(),
                    new MaxDurationAnalyzer(),
                    new AverageDurationAnalyzer(),
                    new BadQualityCountAnalyzer(),
                    new InsomniaNightAnalyzer(),
                    new ChronotypeAnalyzer()
            );

            analyzers.stream()
                    .map(analyzer -> analyzer.apply(sessions))
                    .forEach(result ->
                            System.out.println(result.getDescription() + ": " + result.getValue()));
        }
    }
}