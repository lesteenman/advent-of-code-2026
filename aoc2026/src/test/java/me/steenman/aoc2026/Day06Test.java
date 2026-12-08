package me.steenman.aoc2026;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day06Test {

    @Test
    void test3x3Grid() {
        // Given
        String input = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        Day06 day06 = new Day06();

        // When
        day06.parse(input);
        int middle = day06.getMiddleLight();

        // Then
        assertThat(middle).isEqualTo(6);
    }
}