package me.steenman.aoc.y2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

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

    @Test
    void exampleCasePart2BfsWithRanges() {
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
        String instructions = """
                """;

        // When
        long possibleLocationIdCount = day11.countPossibleLocationIdsDfsAlgorithm(instructions, 2026);

        // Then
        assertThat(possibleLocationIdCount).isEqualTo(255397826);
    }
}