package me.steenman.aoc.y2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day04Test {

    private Day04 day04;

    @BeforeEach
    void setUp() {
        day04 = new Day04();
    }

    static Stream<Arguments> individualExampleCases() {
        return Stream.of(
                Arguments.of("rgbrgbrgbr", 3),
                Arguments.of("?rv", 2),
                Arguments.of("o??v???y", 5),
                Arguments.of("??bg?v??", 4),
                Arguments.of("??b?????", 1),
                Arguments.of("???", 1),
                Arguments.of("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r", 16)
        );
    }

    @ParameterizedTest
    @MethodSource
    void individualExampleCases(String testCase, int expectedCost) {
        // When
        int cost = day04.determineMinimumCost(List.of(testCase));

        // Then
        assertThat(cost).isEqualTo(expectedCost);
    }

    @Test
    void exampleCase() {
        // Given
        List<String> testCase = List.of(
                "rgbrgbrgbr",
                "?rv",
                "o??v???y",
                "??bg?v??",
                "??b?????",
                "???");

        // When
        int cost = day04.determineMinimumCost(testCase);

        // Then
        assertThat(cost).isEqualTo(16);
    }

}