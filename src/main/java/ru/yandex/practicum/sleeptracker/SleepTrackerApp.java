package ru.yandex.practicum.sleeptracker;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.function.Function;

public class SleepTrackerApp {

    public static void main(String[] args) {

        InputStream is = SleepTrackerApp.class
                .getClassLoader()
                .getResourceAsStream("sleep_log.txt");

        if (is == null) {
            throw new RuntimeException("Файл не найден!");
        }

        List<String> lines = new BufferedReader(new InputStreamReader(is))
                .lines()
                .toList();

        List<SleepingSession> sessions = lines.stream()
                .map(SleepSessionParser::parse)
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
                        System.out.println(result.getDescription() + ": " + result.getValue())
                );
    }
}