package ru.yandex.practicum.sleeptracker;


import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public class AvgDurationFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        double avg = sessions.stream()
                .mapToLong(s -> Duration.between(s.getStart(), s.getEnd()).toMinutes())
                .average()
                .orElse(0.0);


        String formattedAvg = String.format("%.2f", avg);

        return new SleepAnalysisResult("Средняя продолжительность сессии (мин)", formattedAvg);
    }
}

