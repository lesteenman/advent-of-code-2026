package me.steenman.aoc.y2026;

import me.steenman.aoc.util.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class Day11Test {

    private static String sample(String name) {
        return FileUtils.readResource(2026, 11, name);
    }

    private Day11 day11;

    @BeforeEach
    void setup() {
        day11 = new Day11();
    }

    @Test
    void exampleCasePart1() {
        // Given
        String instructions = sample("example.txt");

        // When
        long locationId = day11.resolveLocationId(instructions, 2026);

        // Then
        assertThat(locationId).isEqualTo(3545);
    }

    @Test
    void exampleCasePart2BfsWithRanges() {
        // Given
        String instructions = sample("example.txt");

        // When
        long possibleLocationIdCount = day11.countPossibleLocationIdsBfsRangeAlgorithm(instructions, 2026);

        // Then
        Set<Long> expected = Set.of(
                412L, 415L, 416L, 421L, 422L, 423L, 424L, 429L, 430L, 433L, 438L, 441L, 442L, 447L,
                448L, 449L, 450L, 455L, 456L, 459L, 460L, 463L, 464L, 469L, 470L, 471L, 472L, 477L,
                478L, 481L, 486L, 489L, 490L, 495L, 496L, 497L, 498L, 503L, 504L, 507L);
        assertThat(possibleLocationIdCount).isEqualTo(expected.size());
    }

    @Test
    void exampleCasePart2DfsCount() {
        // Given
        String instructions = sample("example.txt");

        // When
        long possibleLocationIdCount = day11.countPossibleLocationIdsDfsAlgorithm(instructions, 2026);

        // Then
        Set<Long> expected = Set.of(
                412L, 415L, 416L, 421L, 422L, 423L, 424L, 429L, 430L, 433L, 438L, 441L, 442L, 447L,
                448L, 449L, 450L, 455L, 456L, 459L, 460L, 463L, 464L, 469L, 470L, 471L, 472L, 477L,
                478L, 481L, 486L, 489L, 490L, 495L, 496L, 497L, 498L, 503L, 504L, 507L);
        assertThat(possibleLocationIdCount).isEqualTo(expected.size());
    }

    @Test
    void exampleCasePart2NaiveApproach() {
        // Given
        String instructions = sample("example.txt");

        // When
        Set<Long> locationId = day11.resolvePossibleLocationIds(instructions, 2026);

        // Then
        Set<Long> expected = Set.of(
                412L, 415L, 416L, 421L, 422L, 423L, 424L, 429L, 430L, 433L, 438L, 441L, 442L, 447L,
                448L, 449L, 450L, 455L, 456L, 459L, 460L, 463L, 464L, 469L, 470L, 471L, 472L, 477L,
                478L, 481L, 486L, 489L, 490L, 495L, 496L, 497L, 498L, 503L, 504L, 507L);
        assertThat(locationId).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    void performanceTestLongerInput() {
        // Given
        // Uses the last 96 instructions of your own puzzle input, so it only runs when that input is present.
        assumeTrue(FileUtils.hasInput(2026, 11), "needs your Day 11 puzzle input in src/main/resources/2026/day11/input.txt");
        List<String> lines = FileUtils.readInput(2026, 11).lines().toList();
        String instructions = String.join("\n", lines.subList(lines.size() - 96, lines.size())) + "\n";

        // When
        long possibleLocationIdCount = day11.countPossibleLocationIdsDfsAlgorithm(instructions, 2026);

        // Then
        assertThat(possibleLocationIdCount).isEqualTo(255397826);
    }
}