package ru.yandex.practicum.sleeptracker;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SleepTrackerAppTest {

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private SleepingSession session(String start, String end, SleepQuality quality) {
        return new SleepingSession(
                LocalDateTime.parse(start, formatter),
                LocalDateTime.parse(end, formatter),
                quality
        );
    }

    @Test
    void parser_shouldParseCorrectly() {

        String line = "01.10.25 23:15;02.10.25 07:30;GOOD";

        SleepingSession session = SleepSessionParser.parse(line);

        assertEquals(2025, session.getStart().getYear());
        assertEquals(10, session.getStart().getMonthValue());
        assertEquals(1, session.getStart().getDayOfMonth());
        assertEquals(23, session.getStart().getHour());
        assertEquals(SleepQuality.GOOD, session.getQuality());
    }

    @Test
    void sessionCount_shouldWork() {

        List<SleepingSession> sessions = List.of(
                session("01.10.25 23:15", "02.10.25 07:30", SleepQuality.GOOD),
                session("02.10.25 23:50", "03.10.25 06:40", SleepQuality.NORMAL),
                session("03.10.25 14:10", "03.10.25 15:00", SleepQuality.NORMAL)
        );

        var result = new SessionCountAnalyzer().apply(sessions);

        assertEquals("3", result.getValue());
    }

    @Test
    void badQuality_shouldCountCorrectly() {

        List<SleepingSession> sessions = List.of(
                session("01.10.25 23:15", "02.10.25 07:30", SleepQuality.BAD),
                session("02.10.25 23:50", "03.10.25 06:40", SleepQuality.GOOD),
                session("03.10.25 23:40", "04.10.25 08:00", SleepQuality.BAD)
        );

        var result = new BadQualityCountAnalyzer().apply(sessions);

        assertEquals("2", result.getValue());
    }

    @Test
    void minMaxAvg_shouldWork() {

        List<SleepingSession> sessions = List.of(
                session("01.10.25 23:15", "02.10.25 07:30", SleepQuality.GOOD), // 495
                session("03.10.25 14:10", "03.10.25 15:00", SleepQuality.NORMAL), // 50
                session("05.10.25 00:10", "05.10.25 06:20", SleepQuality.GOOD) // 370
        );

        var min = new MinDurationAnalyzer().apply(sessions);
        var max = new MaxDurationAnalyzer().apply(sessions);
        var avg = new AverageDurationAnalyzer().apply(sessions);

        assertTrue(min.getValue().toString().contains("50"));
        assertTrue(max.getValue().toString().contains("495"));
        assertNotNull(avg.getValue());
    }

    @Test
    void chronotype_shouldReturnValue() {

        List<SleepingSession> sessions = List.of(
                session("01.10.25 23:15", "02.10.25 07:30", SleepQuality.GOOD),
                session("02.10.25 22:30", "03.10.25 05:50", SleepQuality.GOOD)
        );

        var result = new ChronotypeAnalyzer().apply(sessions);

        assertNotNull(result.getValue());
    }

    @Test
    void insomnia_shouldReturnValidCount() {

        List<SleepingSession> sessions = List.of(
                session("01.10.25 23:15", "02.10.25 07:30", SleepQuality.GOOD),
                session("02.10.25 23:50", "03.10.25 06:40", SleepQuality.NORMAL),
                session("11.10.25 23:10", "12.10.25 07:00", SleepQuality.BAD)
        );

        var result = new InsomniaNightAnalyzer().apply(sessions);

        assertNotNull(result.getValue());
        assertTrue((Long) result.getValue() >= 0);
    }

    @Test
    void emptySessions_shouldNotCrash() {

        var insomnia = new InsomniaNightAnalyzer().apply(List.of());

        assertEquals(0L, insomnia.getValue());
    }

    @Test
    void parser_shouldNormalizeCrossMidnightSession() {

        String line = "01.10.25 23:50;01.10.25 06:30;GOOD";

        SleepingSession session = SleepSessionParser.parse(line);

        assertNotNull(session);

        assertEquals(
                LocalDateTime.parse("02.10.25 06:30", formatter),
                session.getEnd()
        );
    }

    @Test
    void parser_shouldReturnNullForInvalidLine() {

        String line = "$$$$$$$$";

        SleepingSession session = SleepSessionParser.parse(line);

        assertNull(session);
    }
}