package me.steenman.aoc.y2026;

import me.steenman.aoc.util.FileUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day10Test {

    private static String sample(String name) {
        return FileUtils.readResource(2026, 10, name);
    }

    static Stream<Arguments> part1TestCases() {
        return Stream.of(
                Arguments.of(sample("case1.txt"), 28),
                Arguments.of(sample("case2.txt"), 36),
                Arguments.of(sample("case3.txt"), 48)
        );
    }

    @ParameterizedTest
    @MethodSource("part1TestCases")
    void part1IndividualTestCases(String region, int expected) {
        // Given
        Day10 day10 = Day10.from(region);

        // When
        long result = day10.getResultWithDirectedCast();

        // Then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void part1CombinedTestCase() {
        // Given
        String regions = sample("combined.txt");

        Day10 day10 = Day10.from(regions);

        // When
        long result = day10.getResultWithDirectedCast();

        // Then
        assertThat(result).isEqualTo(48384);
    }

    static Stream<Arguments> part2TestCases() {
        return Stream.of(
                Arguments.of(sample("case1.txt"), 21),
                Arguments.of(sample("case2.txt"), 16),
                Arguments.of(sample("case3.txt"), 34)
        );
    }

    @ParameterizedTest
    @MethodSource("part2TestCases")
    void part2IndividualTestCases(String region, int expected) {
        // Given
        Day10 day10 = Day10.from(region);

        // When
        long result = day10.getResultWithBroadcast();

        // Then
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void part2CombinedTestCase() {
        // Given
        String regions = sample("combined.txt");

        Day10 day10 = Day10.from(regions);

        // When
        long result = day10.getResultWithBroadcast();

        // Then
        assertThat(result).isEqualTo(21 * 16 * 34);
    }
}