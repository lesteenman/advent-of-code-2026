package me.steenman.aoc.y2026;

import me.steenman.aoc.model.Coordinate;
import me.steenman.aoc.util.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day09Test {

    private static String sample(String name) {
        return FileUtils.readResource(2026, 9, name);
    }

    private Day09 day09;

    @BeforeEach
    void setup() {
        day09 = new Day09();
    }

    @Test
    void gridTest() {
        // Given
        Day09.Grid grid = Day09.Grid.from(sample("grid-test.txt"));

        // When/then
        assertThat(grid.getWidth()).isEqualTo(6);
        assertThat(grid.getHeight()).isEqualTo(6);

        assertThat(grid.getCharAt(0, 0)).isEqualTo('.');
        assertThat(grid.getCharAt(3, 0)).isEqualTo('#');
        assertThat(grid.getCharAt(0, 2)).isEqualTo('F');
        assertThat(grid.getCharAt(0, 3)).isEqualTo('L');

        grid.setPossibleStates(0, 0, Set.of('F'));
        assertThat(grid.getPossibleStates(0, 0)).isEqualTo(Set.of('F'));

        grid.setPossibleStates(1, 0, Set.of('-', '7', 'F'));
        assertThat(grid.getPossibleStates(1, 0)).isEqualTo(Set.of('-', '7', 'F'));

        // Top left corner can only fit a F
        assertThat(grid.traceCanFit(0, 0, 'F')).isTrue();
        assertThat(grid.traceCanFit(0, 0, 'J')).isFalse();
        assertThat(grid.traceCanFit(0, 0, '7')).isFalse();
        assertThat(grid.traceCanFit(0, 0, 'L')).isFalse();
        assertThat(grid.traceCanFit(0, 0, '-')).isFalse();
        assertThat(grid.traceCanFit(0, 0, '|')).isFalse();

        // Bottom right corner can only fit a J
        assertThat(grid.traceCanFit(5, 5, 'J')).isTrue();
        assertThat(grid.traceCanFit(5, 5, 'F')).isFalse();
        assertThat(grid.traceCanFit(5, 5, '7')).isFalse();
        assertThat(grid.traceCanFit(5, 5, 'L')).isFalse();
        assertThat(grid.traceCanFit(5, 5, '-')).isFalse();
        assertThat(grid.traceCanFit(5, 5, '|')).isFalse();

        // Below the block (#)
        assertThat(grid.traceCanFit(3, 1, 'J')).isFalse();
        assertThat(grid.traceCanFit(3, 1, 'F')).isTrue();
        assertThat(grid.traceCanFit(3, 1, '7')).isTrue();
        assertThat(grid.traceCanFit(3, 1, 'L')).isFalse();
        assertThat(grid.traceCanFit(3, 1, '-')).isTrue();
        assertThat(grid.traceCanFit(3, 1, '|')).isFalse();

        assertThat(grid.getState()).isEqualTo(Day09.GridState.UNSOLVED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"solved-6x6.txt", "solved-3x3.txt"})
    void fullyConnectedGridTest(String sampleName) {
        Day09.Grid grid = Day09.Grid.from(sample(sampleName));
        assertThat(grid.getState()).isEqualTo(Day09.GridState.SOLVED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"unsolved-1.txt", "unsolved-2.txt"})
    void unsolvedGridTest(String sampleName) {
        Day09.Grid grid = Day09.Grid.from(sample(sampleName));
        assertThat(grid.getState()).isEqualTo(Day09.GridState.UNSOLVED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid-1.txt", "invalid-2.txt"})
    void invalidGridTest(String sampleName) {
        Day09.Grid grid = Day09.Grid.from(sample(sampleName));
        assertThat(grid.getState()).isEqualTo(Day09.GridState.INVALID);
    }

    static Stream<Arguments> part1TestCases() {
        return Stream.of(Arguments.of(sample("case1.txt"), sample("case1-part1-expected.txt"), 290521
                ),
                Arguments.of(sample("case2.txt"), sample("solved-3x3.txt"), 50104
                ), Arguments.of(sample("case3.txt"), sample("case3-part1-expected.txt"), 1853455));
    }

    @ParameterizedTest
    @MethodSource("part1TestCases")
    void solvePartialExamplesPart1(String input, String expectedPrint, int expectedTime) {
        // When
        Day09.Outcome solve = day09.solvePartial(input);

        // Then
        assertThat(solve.printedTrace()).isEqualToIgnoringWhitespace(expectedPrint);
        assertThat(solve.printTime()).isEqualTo(expectedTime);
    }

    @Test
    void localCycleTest() {
        Day09.Grid gridWithCycle = Day09.Grid.from(sample("local-cycle.txt"));
        assertThat(gridWithCycle.getState()).isEqualTo(Day09.GridState.INVALID);

        Day09.Grid openEndedGrid = Day09.Grid.from(sample("local-open-ended.txt"));
        assertThat(openEndedGrid.getState()).isEqualTo(Day09.GridState.UNSOLVED);

        Day09.Grid solvedGrid = Day09.Grid.from(sample("solved-3x3.txt"));
        assertThat(solvedGrid.getState()).isEqualTo(Day09.GridState.SOLVED);
    }

    static Stream<Arguments> part2TestCases() {
        return Stream.of(Arguments.of(sample("case1.txt"), sample("solved-6x6.txt"), 662985
                ),
                Arguments.of(sample("case2.txt"), sample("solved-3x3.txt"), 50104
                ), Arguments.of(sample("case3.txt"), sample("case3-part2-expected.txt"), 2663193));
    }

    @ParameterizedTest
    @MethodSource("part2TestCases")
    void solveFullExamplesPart2(String input, String expectedPrint, int expectedTime) {
        // When
        Day09.Outcome solve = day09.solveFull(input);

        // Then
        assertThat(solve.printedTrace()).isEqualToIgnoringWhitespace(expectedPrint);
        assertThat(solve.printTime()).isEqualTo(expectedTime);
    }

    @Test
    void gridConnectedness() {
        // Given
        Day09.Grid grid = Day09.Grid.from(sample("connectedness.txt"));

        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(1, 0))).isTrue();
        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(0, 1))).isTrue();
        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(1, 1))).isFalse();
        assertThat(grid.isConnected(new Coordinate(0, 1), new Coordinate(1, 1))).isFalse();
        assertThat(grid.isConnected(new Coordinate(1, 1), new Coordinate(2, 1))).isTrue();
    }
}