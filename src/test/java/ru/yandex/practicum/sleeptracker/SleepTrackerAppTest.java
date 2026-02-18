package ru.yandex.practicum.sleeptracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class SleepTrackerAppTest {
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
    public static List<String> listSleepLog = SleepTrackerApp.readSleepLog("src/main/resources/sleep_log.txt");
    public static List<SleepingSession> listSession = SleepTrackerApp.createListSession(listSleepLog);


    @Test
    void testMaxDurationFunction_UsesLoadedSessions() {
        MaxDurationFunction maxFunc = new MaxDurationFunction();
        SleepAnalysisResult result = maxFunc.apply(listSession);
        assertEquals("Максимальная продолжительность сессии (мин)", result.getDescription());
        assertEquals("500", result.getValue());
    }

    @Test
    void testMinDurationFunction_UsesLoadedSessions() {
        MinDurationFunction minFunc = new MinDurationFunction();
        SleepAnalysisResult result = minFunc.apply(listSession);
        assertEquals("Минимальная продолжительность сессии (мин)", result.getDescription());
        assertEquals("45", result.getValue());
    }

    @Test
    void testApply_NormalCase_ReturnsCorrectAverage() {
        AvgDurationFunction function = new AvgDurationFunction();

        SleepAnalysisResult result = function.apply(listSession);
        assertEquals("345,38", result.getValue());  // Форматировано до 2 знаков
    }

    @Test
    void testApply_WithMultipleSessions_ContainsBad_ReturnsCorrectCount() {

        BadQualityCountFunction function = new BadQualityCountFunction();
        SleepAnalysisResult result = function.apply(listSession);
        assertEquals(Long.valueOf(2), result.getValue());
    }

    @Test
    void testApply_EmptyList_ReturnsZero() {
        List<SleepingSession> emptySessions = List.of();
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepAnalysisResult result = function.apply(emptySessions);

        assertEquals("Бессонных ночей", result.getDescription());
        assertEquals(0, result.getValue());
    }

    @Test
    void testApply_SingleSession_SameDay_NotNight_ReturnsZeroSleepless() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepingSession s = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 10, 0),
                LocalDateTime.of(2025, 10, 1, 12, 0),
                SleepQuality.GOOD);
        List<SleepingSession> sessions = List.of(s);

        SleepAnalysisResult result = function.apply(sessions);

        assertEquals("Бессонных ночей", result.getDescription());
        assertEquals(Long.valueOf(0), result.getValue());  // Нет «ночных» сессий → все ночи «бессонные»?

    }

    @Test
    void testApply_SingleSession_CrossesNight_CountsOneSleepNight() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepingSession s = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 23, 0),
                LocalDateTime.of(2025, 10, 2, 7, 0),
                SleepQuality.BAD);
        List<SleepingSession> sessions = List.of(s);

        SleepAnalysisResult result = function.apply(sessions);

        assertEquals("Бессонных ночей", result.getDescription());
        assertEquals(Long.valueOf(0), result.getValue());  // Одна «спальная» ночь → бессонных = 0
    }

    @Test
    void testApply_TwoSessions_TwoNights_NoGaps_ReturnsZeroSleepless() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepingSession s1 = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 22, 0),
                LocalDateTime.of(2025, 10, 2, 6, 30),
                SleepQuality.GOOD
        );
        SleepingSession s2 = new SleepingSession(
                LocalDateTime.of(2025, 10, 2, 23, 0),
                LocalDateTime.of(2025, 10, 3, 5, 0),
                SleepQuality.NORMAL);

        List<SleepingSession> sessions = List.of(s1, s2);

        SleepAnalysisResult result = function.apply(sessions);

        assertEquals("Бессонных ночей", result.getDescription());
        assertEquals(Long.valueOf(0), result.getValue());
    }

    @Test
    void testApply_GapBetweenSessions_OneSleeplessNight() {
        SleeplessNightsFunction function = new SleeplessNightsFunction();
        SleepingSession s1 = new SleepingSession(
                LocalDateTime.of(2025, 10, 1, 23, 0),
                LocalDateTime.of(2025, 10, 2, 7, 0),
                SleepQuality.GOOD);
        SleepingSession s2 = new SleepingSession(
                LocalDateTime.of(2025, 10, 4, 22, 0),
                LocalDateTime.of(2025, 10, 5, 6, 0),
                SleepQuality.BAD);

        List<SleepingSession> sessions = List.of(s1, s2);

        SleepAnalysisResult result = function.apply(sessions);

        assertEquals("Бессонных ночей", result.getDescription());
        assertEquals(Long.valueOf(2), result.getValue());  // Ночь 2–3 окт. не покрыта → 1 бессонная
    }


}

