package ru.yandex.practicum.sleeptracker;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;

public class SleepTrackerApp {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
    private static List<Function<List<SleepingSession>, SleepAnalysisResult>> analysisFunction = new ArrayList<>();

    public static void main(String[] args) {
        List<String> listSleepLog;
        List<SleepingSession> listSession = null;

        analysisFunction.add(new TotalSessionsFunction());
        analysisFunction.add(new MinDurationFunction());
        analysisFunction.add(new MaxDurationFunction());
        analysisFunction.add(new AvgDurationFunction());
        analysisFunction.add(new SleeplessNightsFunction());
        analysisFunction.add(new ChronotypeFunction());


        Scanner scanner = new Scanner(System.in);

        System.out.println("Добро пожаловать в Анализатор снов!");

        while (true) {

            printMenu();
            System.out.print("Выберите команду (1–3): ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    if (listSession != null) {
                        System.out.println("Лог снов уже загружен.");
                        continue;
                    }
                    try {

                        listSleepLog = readSleepLog("src/main/resources/sleep_log.txt");
                        listSession = createListSession(listSleepLog);

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "2":
                    if (listSession == null) {
                        System.out.println("Сначала загрузите лог снов.");
                        continue;
                    } else {
                        runAnalysis(listSession);
                    }
                    break;
                case "3":
                    System.out.println("Выход из приложения.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверная команда");
            }
        }

    }

    static List<String> readSleepLog(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath, UTF_8))) {
            return br.lines()
                    .filter(line -> ! line.trim().isEmpty())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке лога снов: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private static SleepingSession parseLine(String line) throws IllegalArgumentException {
        String[] parseLine = line.split(";");
        if (parseLine.length != 3) {
            throw new IllegalArgumentException("Некорректный формат строки: " + line);
        }
        LocalDateTime start = LocalDateTime.parse(parseLine[0], DATE_TIME_FORMAT);
        LocalDateTime end = LocalDateTime.parse(parseLine[1], DATE_TIME_FORMAT);
        SleepQuality quality = SleepQuality.valueOf(parseLine[2].trim());

        return new SleepingSession(start, end, quality);
    }

    static List<SleepingSession> createListSession(List<String> sleepLog) {
        return sleepLog.stream()
                .map(SleepTrackerApp::parseLine)
                .toList();
    }

    private static void runAnalysis(List<SleepingSession> sessions) {
        System.out.println("\n=== Результаты анализа ===");

        analysisFunction.stream()
                .map(func -> func.apply(sessions))
                .forEach(System.out::println);
    }

    private static void printMenu() {
        System.out.println("\n=== Меню ===");
        System.out.println("1. Загрузить логи сна");
        System.out.println("2. Вывести анализ сна");
        System.out.println("3. Выйти");
    }

}