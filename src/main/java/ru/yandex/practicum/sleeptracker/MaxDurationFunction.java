package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class MaxDurationFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {


        Comparator<SleepingSession> byDuration = (s1, s2) -> {
            long duration1 = Duration.between(s1.getStart(), s1.getEnd()).toMinutes();
            long duration2 = Duration.between(s2.getStart(), s2.getEnd()).toMinutes();
            return Long.compare(duration1, duration2);
        };


        SleepingSession maxSession = sessions.stream()
                .max(byDuration)
                .get();

        long maxMinutes = Duration.between(maxSession.getStart(), maxSession.getEnd()).toMinutes();

        return new SleepAnalysisResult("Максимальная продолжительность сессии (мин)",
                String.valueOf(maxMinutes));
    }
}
