package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class Day01 {

    static void main(String[] args) {
        log.info("result: {}", perform("real-input.txt", false));
    }

    public static int perform(String filename, boolean mostCommon) {
        List<Integer> integers = parseFile(filename);
        Map<Integer, Integer> counts = new HashMap<>();
        integers.forEach(i -> counts.put(i, counts.getOrDefault(i, 0) + 1));

        List<Integer> sorted = counts.entrySet().stream()
                .sorted((a, b) -> mostCommon ? b.getValue() - a.getValue() : a.getValue() - b.getValue())
                .map(Map.Entry::getKey)
                .toList();

        return sorted.get(0) * sorted.get(1) * sorted.get(2);
    }

    private static List<Integer> parseFile(String filename) {
        Path path;
        try {
            path = Path.of(ClassLoader.getSystemResource("day01/%s".formatted(filename)).toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Could not read input file", e);
        }
//        Path path = Path.of("src/main/resources/day01/%s".formatted(filename));
        log.debug("Reading input from {}", path.toAbsolutePath());

        List<String> strings;
        try {
            strings = Files.readAllLines(path);
        } catch (IOException e) {
            throw new RuntimeException("could not read input file", e);
        }

        return strings.stream()
                .map(Integer::parseInt)
                .toList();
    }
}
