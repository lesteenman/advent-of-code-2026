package me.steenman.aoc.y2026;

import me.steenman.aoc.util.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day03Test {

    private static String sample(String name) {
        return FileUtils.readResource(2026, 3, name);
    }

    private Day03 day03;

    @BeforeEach
    public void setUp() {
        day03 = new Day03();
    }

    static Stream<Arguments> exampleCases() {
        return Stream.of(
                Arguments.of(sample("example-01.txt"), 1),
                Arguments.of(sample("example-02.txt"), 1),
                Arguments.of(sample("example-03.txt"), 1),
                Arguments.of(sample("example-04.txt"), 1),
                Arguments.of(sample("example-05.txt"), 2),
                Arguments.of(sample("example-06.txt"), 2),
                Arguments.of(sample("example-07.txt"), 2),
                Arguments.of(sample("example-08.txt"), 2),
                Arguments.of(sample("example-09.txt"), 5),
                Arguments.of(sample("example-10.txt"), 30)
        );
    }

    @ParameterizedTest
    @MethodSource
    void exampleCases(String map, int expected) {
        assertEquals(expected, Day03.solve(map, false));
    }

    static Stream<Arguments> rotatedCases() {
        return Stream.of(
                Arguments.of(sample("example-01.txt"), 1),
                Arguments.of(sample("rotated-02.txt"), 1),
                Arguments.of(sample("rotated-03.txt"), 1),
                Arguments.of(sample("rotated-04.txt"), 1),
                Arguments.of(sample("rotated-05.txt"), 6),
                Arguments.of(sample("rotated-06.txt"), 6),
                Arguments.of(sample("rotated-07.txt"), 5),
                Arguments.of(sample("rotated-08.txt"), 196)
        );
    }

    @ParameterizedTest
    @MethodSource
    void rotatedCases(String map, int expected) {
        assertEquals(expected, Day03.solve(map, true));
    }
}