package ru.yandex.practicum.sleeptracker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.*;

public class ChronotypeFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        Map<Chronotype, Integer> counts = sessions.stream()
                .filter(session -> isNightSession(session.getStart(), session.getEnd()))
                .collect(groupingBy(
                        session -> classifyNight(
                                session.getStart().toLocalTime(),
                                session.getEnd().toLocalTime()
                        ),
                        collectingAndThen(counting(), Long::intValue)
                ));

        Chronotype dominantType = determineDominantType(counts);
        return new SleepAnalysisResult("Хронотип пользователя", dominantType.name());
    }

    private boolean isNightSession(LocalDateTime start, LocalDateTime end) {
        LocalDate startDate = start.toLocalDate();
        LocalDate endDate = end.toLocalDate();

        if (! startDate.equals(endDate)) {
            return true;
        }

        LocalTime nightStart = LocalTime.MIDNIGHT;
        LocalTime nightEnd = LocalTime.of(6, 0);
        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();

        return startTime.isBefore(nightEnd) && endTime.isAfter(nightStart);
    }

    private Chronotype classifyNight(LocalTime startTime, LocalTime endTime) {
        if (startTime.isAfter(LocalTime.of(23, 0)) && endTime.isAfter(LocalTime.of(9, 0))) {
            return Chronotype.СОВА;
        } else if (startTime.isBefore(LocalTime.of(22, 0)) && endTime.isBefore(LocalTime.of(7,
                0))) {
            return Chronotype.ЖАВОРОНОК;
        } else {
            return Chronotype.ГОЛУБЬ;
        }
    }

    private Chronotype determineDominantType(Map<Chronotype, Integer> counts) {
        if (counts.isEmpty()) {
            return Chronotype.ГОЛУБЬ;
        }

        int maxCount = counts.values().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        List<Chronotype> allTypes = List.of(Chronotype.СОВА, Chronotype.ЖАВОРОНОК, Chronotype.ГОЛУБЬ);
        List<Chronotype> leaders = allTypes.stream()
                .filter(type -> counts.getOrDefault(type, 0).equals(maxCount))
                .toList();

        return (leaders.size() == 1) ? leaders.get(0) : Chronotype.ГОЛУБЬ;
    }


}