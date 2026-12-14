package me.steenman.aoc.y2026;

import me.steenman.aoc.util.FileUtils;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day12Test {

    private static String sample(String name) {
        return FileUtils.readResource(2026, 12, name);
    }

    @Test
    void testPart1NoRecursiveExpansion() {
        // Given
        String testInput = sample("example.txt");
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(0, 'T');

        // Then
        assertThat(steps).isEqualTo(6);
    }

    @Test
    void testPart1Mundane() {
        // Given
        String testInput = sample("example.txt");
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(1, 'T');

        // Then
        assertThat(steps).isEqualTo(40);
    }

    @Test
    void testPart1Recursive() {
        // Given
        String testInput = sample("example.txt");
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(9, 'T');

        // Then
        assertThat(steps).isEqualTo(19472200);
    }

}