package me.steenman.aoc.y2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc.util.FileUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class Day01 {

    static void main() {
        log.info("result: {}", perform("input.txt", false));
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
        return FileUtils.readFileAsString("2026/day01", filename).lines()
                .map(Integer::parseInt)
                .toList();
    }
}
