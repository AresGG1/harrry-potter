package edu.pro;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.regex.Pattern;

public class Main {

    private static final int TOP_WORDS_COUNT = 30;
    private static final int INITIAL_MAP_CAPACITY = 10000;
    private static final Pattern NON_LETTERS = Pattern.compile("[^a-z ]+");
    private static final Pattern SPACES = Pattern.compile(" +");

    public static Map<String, Integer> countFrequencies(String filePath) throws IOException {
        Map<String, Integer> frequencies = new HashMap<>(INITIAL_MAP_CAPACITY);

        Files.lines(Paths.get(filePath), StandardCharsets.ISO_8859_1)
                .map(line -> NON_LETTERS.matcher(line.toLowerCase()).replaceAll(" "))
                .flatMap(SPACES::splitAsStream)
                .filter(word -> !word.isEmpty())
                .forEach(word -> frequencies.merge(word, 1, Integer::sum));

        return frequencies;
    }

    public static void printTopWords(Map<String, Integer> frequencies, int count, PrintStream out) {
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
        Arrays.sort(topEntries, (a, b) -> b.getValue() - a.getValue());

        StringBuilder sb = new StringBuilder(512);
        for (Map.Entry<String, Integer> entry : topEntries) {
            sb.append(entry.getKey()).append(' ').append(entry.getValue()).append('\n');
        }
        out.print(sb);
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(new BufferedOutputStream(System.out, 8192), true);

        out.println("=== FEATURE BRANCH (після оптимізації) ===");
        out.println();

        long startTime = System.nanoTime();

        try {
            Map<String, Integer> frequencies = countFrequencies("src/edu/pro/txt/harry.txt");

            printTopWords(frequencies, TOP_WORDS_COUNT, out);

            frequencies = null;

        } catch (IOException e) {
            System.err.println("Помилка читання файлу: " + e.getMessage());
            return;
        }

        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;

        out.println();
        out.println("-------------------------------");
        out.println("Час виконання: " + durationMs + " мс");
        out.println("-------------------------------");
        out.flush();
    }
}
