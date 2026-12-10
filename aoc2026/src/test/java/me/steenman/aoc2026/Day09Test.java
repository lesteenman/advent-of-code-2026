package me.steenman.aoc2026;

import me.steenman.aoc2026.model.Coordinate;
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

    private Day09 day09;

    @BeforeEach
    void setup() {
        day09 = new Day09();
    }

    @Test
    void gridTest() {
        // Given
        Day09.Grid grid = Day09.Grid.from("""
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                """);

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
    @ValueSource(strings = {"""
            F-7#F7
            L7|FJ|
            FJLJFJ
            L7F7L7
            FJ|L7|
            L-J#LJ
            """, """
            F-7
            |#|
            L-J
            """
    })
    void fullyConnectedGridTest(String input) {
        Day09.Grid grid = Day09.Grid.from(input);
        assertThat(grid.getState()).isEqualTo(Day09.GridState.SOLVED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"""
            F-7#F7
            L7|FJ|
            FJLJFJ
            L7F7L7
            FJ|L.|
            L-J#LJ
            """, """
            ...
            |#|
            L-J
            """
    })
    void unsolvedGridTest(String input) {
        Day09.Grid grid = Day09.Grid.from(input);
        assertThat(grid.getState()).isEqualTo(Day09.GridState.UNSOLVED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"""
            F-7#F7
            L7|FJ|
            FJLJFJ
            L7F7L7
            FJ|L||
            L-J#LJ
            """, """
            J#7
            |#|
            L-J
            """
    })
    void invalidGridTest(String input) {
        Day09.Grid grid = Day09.Grid.from(input);
        assertThat(grid.getState()).isEqualTo(Day09.GridState.INVALID);
    }

    static Stream<Arguments> part1TestCases() {
        return Stream.of(Arguments.of("""
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                        """, """
                        F-7#F7
                        L.....
                        F..JF.
                        L..7..
                        F.....
                        L-J#LJ
                        """, 290521
                ),
                Arguments.of("""
                        ...
                        .#.
                        ...
                        """, """
                        F-7
                        |#|
                        L-J
                        """, 50104
                ), Arguments.of("""
                        ..........
                        .|.F..|...
                        ..|....-..
                        ...L.F-..J
                        L...#...-.
                        .....-...|
                        ..7#L..|..
                        |.........
                        ..||..-.-.
                        ..........
                        """, """
                        F7F-.....7
                        |||F..|L..
                        ..||FJL-..
                        ...LJF-..J
                        L..7#L..-7
                        F..JF-.F7|
                        |F7#L..|||
                        |||F...JLJ
                        ||||..---7
                        LJLJL----J
                        """, 1853455));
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
        Day09.Grid gridWithCycle = Day09.Grid.from("""
                F-7#F7
                L-J...
                F..JF.
                L..7..
                F.....
                L-J#LJ
                """);
        assertThat(gridWithCycle.getState()).isEqualTo(Day09.GridState.INVALID);

        Day09.Grid openEndedGrid = Day09.Grid.from("""
                F-7#F7
                L-....
                F..JF.
                L..7..
                F.....
                L-J#LJ
                """);
        assertThat(openEndedGrid.getState()).isEqualTo(Day09.GridState.UNSOLVED);

        Day09.Grid solvedGrid = Day09.Grid.from("""
                F-7
                |#|
                L-J
                """);
        assertThat(solvedGrid.getState()).isEqualTo(Day09.GridState.SOLVED);
    }

    static Stream<Arguments> part2TestCases() {
        return Stream.of(Arguments.of("""
                        ...#..
                        ......
                        F...F.
                        L..7..
                        ......
                        ...#..
                        """, """
                        F-7#F7
                        L7|FJ|
                        FJLJFJ
                        L7F7L7
                        FJ|L7|
                        L-J#LJ
                        """, 662985
                ),
                Arguments.of("""
                        ...
                        .#.
                        ...
                        """, """
                        F-7
                        |#|
                        L-J
                        """, 50104
                ), Arguments.of("""
                        ..........
                        .|.F..|...
                        ..|....-..
                        ...L.F-..J
                        L...#...-.
                        .....-...|
                        ..7#L..|..
                        |.........
                        ..||..-.-.
                        ..........
                        """, """
                        F7F-7F7F-7
                        |||FJ||L7|
                        ||||FJL-J|
                        |LJLJF---J
                        L--7#L---7
                        F--JF-7F7|
                        |F7#L7||||
                        |||F7|LJLJ
                        |||||L---7
                        LJLJL----J
                        """, 2663193));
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
        Day09.Grid grid = Day09.Grid.from("""
                F7F7
                |LJ|
                L--J
                """);

        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(1, 0))).isTrue();
        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(0, 1))).isTrue();
        assertThat(grid.isConnected(new Coordinate(0, 0), new Coordinate(1, 1))).isFalse();
        assertThat(grid.isConnected(new Coordinate(0, 1), new Coordinate(1, 1))).isFalse();
        assertThat(grid.isConnected(new Coordinate(1, 1), new Coordinate(2, 1))).isTrue();
    }
}