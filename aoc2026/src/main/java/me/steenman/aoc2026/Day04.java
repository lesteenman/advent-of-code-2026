package me.steenman.aoc2026;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Day04 {

    public int determineMinimumCost(List<String> input) {
        return input.stream()
                .map(this::determineMinimumCost)
                .reduce(0, Integer::sum);
    }

    private int determineMinimumCost(String input) {
        int prefixLength = 1;
        while (prefixLength < input.length()) {
            boolean matches = true;
            String prefix = input.substring(0, prefixLength);
            System.out.printf("trying: %s%n", prefix);

            for (int i = prefixLength; i < input.length(); i++) {
                char matchChar = input.charAt(i);
                char prefixChar = prefix.charAt(i % prefixLength);
                System.out.printf("\t%d - comparing %c to %c%n", i, matchChar, prefixChar);
                if (prefixChar == '?' && matchChar != '?') {
                    prefix = prefix.substring(0, i % prefixLength) + matchChar + prefix.substring(i % prefixLength + 1);
                    System.out.printf("\t\tUpdated prefix to %s%n", prefix);
                } else if (matchChar == '?' || matchChar == prefixChar) {
                    System.out.printf("\t\tStill possible: %s at length %d%n", prefix, i);
                } else {
                    System.out.printf("\t\tFailed at length %d%n", i);
                    matches = false;
                    break;
                }
            }

            if (matches) {
                System.out.printf("Found prefix of length %s: %s%n", prefixLength, prefix);
                return prefixLength;
            }

            prefixLength += 1;
        }

        return prefixLength;
    }

    static void main() {
        Path path;
        try {
            path = Path.of(ClassLoader.getSystemResource("day04/input.txt").toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Could not read input file", e);
        }

        List<String> strings;
        try {
            strings = Files.readAllLines(path);
        } catch (IOException e) {
            throw new RuntimeException("could not read input file", e);
        }

        Day04 day04 = new Day04();
        int result1 = day04.determineMinimumCost(strings);

        String combinedString = String.join("", strings);
        int result2 = day04.determineMinimumCost(combinedString);

        System.out.println("part 1: " + result1);
        System.out.println("part 2: " + result2);
    }
}
