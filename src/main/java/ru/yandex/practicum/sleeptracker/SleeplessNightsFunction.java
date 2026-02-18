package ru.yandex.practicum.sleeptracker;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.util.List;
import java.util.function.Function;

public class SleeplessNightsFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Бессонных ночей", 0);
        }


        LocalDateTime firstStart = sessions.get(0).getStart();
        LocalDateTime lastEnd = sessions.stream()
                .map(SleepingSession::getEnd)
                .max(LocalDateTime::compareTo)
                .get();

        LocalDate startDate = firstStart.toLocalDate();
        LocalDate endDate = lastEnd.toLocalDate();


        Period period = Period.between(startDate, endDate);
        long totalNights = period.getDays();


        long sleepNights = sessions.stream()
                .filter(s -> {
                    LocalDateTime start = s.getStart();
                    LocalDateTime end = s.getEnd();

                    if (! start.toLocalDate().equals(end.toLocalDate())) {
                        return true;
                    }

                    LocalTime startTime = start.toLocalTime();
                    LocalTime endTime = end.toLocalTime();


                    LocalTime night_start = LocalTime.of(0, 0);
                    LocalTime night_end = LocalTime.of(6, 0);


                    return startTime.isBefore(night_end) && endTime.isAfter(night_start);
                })
                .map(s -> s.getStart().toLocalDate())
                .distinct()
                .count();

        long sleepless = totalNights - sleepNights;
        return new SleepAnalysisResult("Бессонных ночей", sleepless);
    }
}