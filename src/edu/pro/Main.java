package edu.pro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.regex.Pattern;

public class Main {

    private static final int TOP_WORDS_COUNT = 30;
    private static final int INITIAL_MAP_CAPACITY = 10000;
    private static final Pattern NON_LETTERS = Pattern.compile("[^A-Za-z ]+");
    private static final Pattern SPACES = Pattern.compile(" +");

    public static Map<String, Integer> countFrequencies(String filePath) throws IOException {
        Map<String, Integer> frequencies = new HashMap<>(INITIAL_MAP_CAPACITY);

        Files.lines(Paths.get(filePath), StandardCharsets.ISO_8859_1)
                .map(line -> NON_LETTERS.matcher(line).replaceAll(" "))
                .map(line -> line.toLowerCase(Locale.ROOT))
                .flatMap(line -> SPACES.splitAsStream(line))
                .filter(word -> !word.isEmpty())
                .forEach(word -> frequencies.merge(word, 1, Integer::sum));

        return frequencies;
    }

    public static void printTopWords(Map<String, Integer> frequencies, int count) {
        PriorityQueue<Map.Entry<String, Integer>> minHeap = new PriorityQueue<>(
                count + 1,
                Comparator.comparingInt(Map.Entry::getValue)
        );

        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > count) {
                minHeap.poll();
            }
        }

        Map.Entry<String, Integer>[] topEntries = minHeap.toArray(new Map.Entry[0]);

        for (int i = topEntries.length - 1; i >= 0; i--) {
            int minIndex = i;
            for (int j = 0; j < i; j++) {
                if (topEntries[j].getValue() < topEntries[minIndex].getValue()) {
                    minIndex = j;
                }
            }
            Map.Entry<String, Integer> temp = topEntries[i];
            topEntries[i] = topEntries[minIndex];
            topEntries[minIndex] = temp;
        }

        for (Map.Entry<String, Integer> entry : topEntries) {
            System.out.printf("%s %d%n", entry.getKey(), entry.getValue());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== FEATURE BRANCH (після оптимізації) ===");
        System.out.println();

        long startTime = System.nanoTime();

        try {
            Map<String, Integer> frequencies = countFrequencies("src/edu/pro/txt/harry.txt");

            printTopWords(frequencies, TOP_WORDS_COUNT);

            frequencies = null;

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
