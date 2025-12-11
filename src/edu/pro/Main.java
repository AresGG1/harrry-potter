package edu.pro;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Main {

    private static final int TOP_WORDS_COUNT = 30;

    public static String cleanText(String filePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(filePath)));
        content = content.replaceAll("[^A-Za-z ]"," ").toLowerCase(Locale.ROOT);
        return content;
    }

    public static String[] getWords(String content) {
        return content.split(" +");
    }

    public static Map<String, Integer> countFrequencies(String[] words) {
        Map<String, Integer> frequencies = new HashMap<>();
        for (String word : words) {
            if (!word.isEmpty()) {
                frequencies.put(word, frequencies.getOrDefault(word, 0) + 1);
            }
        }
        return frequencies;
    }

    public static String[] getDistinctsWithFrequencies(Map<String, Integer> frequencies) {
        String[] distincts = new String[frequencies.size()];
        int i = 0;
        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            distincts[i] = entry.getKey() + " " + entry.getValue();
            i++;
        }
        return distincts;
    }

    public static void printTopWords(String[] distincts, int count) {
        Arrays.sort(distincts, Comparator.comparing(str
                -> Integer.valueOf(str.replaceAll("[^0-9]", ""))));

        int limit = Math.min(count, distincts.length);
        for (int i = 0; i < limit; i++) {
            System.out.println(distincts[distincts.length - 1 - i]);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== MASTER BRANCH (до оптимізації) ===");
        System.out.println();

        long startTime = System.nanoTime();

        try {
            String content = cleanText("src/edu/pro/txt/harry.txt");

            String[] words = getWords(content);

            Map<String, Integer> frequencies = countFrequencies(words);

            String[] distincts = getDistinctsWithFrequencies(frequencies);

            printTopWords(distincts, TOP_WORDS_COUNT);

        } catch (IOException e) {
            System.err.println("Помилка читання файлу: " + e.getMessage());
            return;
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        System.out.println();
        System.out.println("-------------------------------");
        System.out.println("Час виконання: " + durationMs + " мс");
        System.out.println("-------------------------------");
    }
}
