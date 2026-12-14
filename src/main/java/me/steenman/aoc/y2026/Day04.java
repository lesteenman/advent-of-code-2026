package me.steenman.aoc.y2026;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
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
            log.debug("trying: {}", prefix);

            for (int i = prefixLength; i < input.length(); i++) {
                char matchChar = input.charAt(i);
                char prefixChar = prefix.charAt(i % prefixLength);
                log.debug("\t{} - comparing {} to {}", i, matchChar, prefixChar);
                if (prefixChar == '?' && matchChar != '?') {
                    prefix = prefix.substring(0, i % prefixLength) + matchChar + prefix.substring(i % prefixLength + 1);
                    log.debug("\t\tUpdated prefix to {}", prefix);
                } else if (matchChar == '?' || matchChar == prefixChar) {
                    log.debug("\t\tStill possible: {} at length {}", prefix, i);
                } else {
                    log.debug("\t\tFailed at length {}", i);
                    matches = false;
                    break;
                }
            }

            if (matches) {
                log.debug("Found prefix of length {}: {}", prefixLength, prefix);
                return prefixLength;
            }

            prefixLength += 1;
        }

        return prefixLength;
    }

    static void main() {
        Path path;
        try {
            path = Path.of(ClassLoader.getSystemResource("2026/day04/input.txt").toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Could not read grid file", e);
        }

        List<String> strings;
        try {
            strings = Files.readAllLines(path);
        } catch (IOException e) {
            throw new RuntimeException("could not read grid file", e);
        }

        Day04 day04 = new Day04();
        int result1 = day04.determineMinimumCost(strings);

        String combinedString = String.join("", strings);
        int result2 = day04.determineMinimumCost(combinedString);

        log.info("part 1: {}", result1);
        log.info("part 2: {}", result2);
    }
}
