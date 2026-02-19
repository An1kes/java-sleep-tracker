package ru.yandex.practicum.sleeptracker;


import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class AvgDurationFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        double avg = sessions.stream()
                .filter(s -> s.getStart() != null && s.getEnd() != null)
                .mapToLong(s -> Duration.between(s.getStart(), s.getEnd()).toMinutes())
                .average()
                .orElse(0.0);


        return new SleepAnalysisResult("Средняя продолжительность сессии (Округлено до целого числа в мин)",
                Math.round(avg));
    }
}

