package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class MinDurationFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {

        Comparator<SleepingSession> byDuration = (s1, s2) -> {
            long duration1 = Duration.between(s1.getStart(), s1.getEnd()).toMinutes();
            long duration2 = Duration.between(s2.getStart(), s2.getEnd()).toMinutes();
            return Long.compare(duration1, duration2);
        };


        SleepingSession minSession = sessions.stream()
                .min(byDuration)
                .get();

        long minMinutes = Duration.between(minSession.getStart(), minSession.getEnd()).toMinutes();

        return new SleepAnalysisResult("Минимальная продолжительность сессии (мин)",
                String.valueOf(minMinutes));
    }
}