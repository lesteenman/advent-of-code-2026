package me.steenman.aoc2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day11Test {

    private Day11 day11;

    @BeforeEach
    void setup() {
        day11 = new Day11();
    }

    @Test
    void exampleCasePart1() {
        // Given
        String instructions = """
                acc = acc + 48 if acc < 460
                acc = 1538 - acc
                acc = 2109 - acc if acc > 1055
                acc = acc + 513
                acc = acc + -8 if acc > 1554
                acc = 3937 - acc
                acc = 4773 - acc if acc > 2385
                acc = acc + 1 if acc > 2380
                acc = 4765 - acc if acc < 2382
                acc = acc + -1 if acc < 2384
                acc = 4769 - acc if acc < 2385
                acc = acc + -359
                """;

        // When
        long locationId = day11.resolveLocationId(instructions, 2026);

        // Then
        assertThat(locationId).isEqualTo(3545);
    }

}