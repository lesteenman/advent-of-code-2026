package me.steenman.aoc.y2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day03Test {

    private Day03 day03;

    @BeforeEach
    public void setUp() {
        day03 = new Day03();
    }

    static Stream<Arguments> exampleCases() {
        return Stream.of(
                Arguments.of("""
                        #...#
                        .....
                        .....
                        .....
                        #...#
                        """, 1),
                Arguments.of("""
                        .#..#
                        .....
                        .....
                        .#..#
                        .....""", 1),
                Arguments.of("""
                        .....
                        .....
                        .##..
                        .##..
                        .....""", 1),
                Arguments.of("""
                        #.###
                        .##.#
                        ##.##
                        .#.#.
                        .##.#""", 1),
                Arguments.of("""
                        #..#
                        .##.
                        .##.
                        #..#
                        """, 2),
                Arguments.of("""
                        #...#
                        .....
                        ..#.#
                        .....
                        #.#.#
                        """, 2),
                Arguments.of("""
                        #...#..
                        .......
                        ..#...#
                        .......
                        #...#..
                        .......
                        ..#...#
                        """, 2),
                Arguments.of("""
                       .##..
                       .##.#
                       .....
                       #.##.
                       ..##.""", 2),
                Arguments.of("""
                        #.#.#
                        .....
                        #.#.#
                        .....
                        #.#.#
                        """, 5),
                Arguments.of("""
                        #####
                        #####
                        #####
                        #####
                        #####
                        """, 30)
        );
    }

    @ParameterizedTest
    @MethodSource
    void exampleCases(String map, int expected) {
        assertEquals(expected, Day03.solve(map, false));
    }

    static Stream<Arguments> rotatedCases() {
        return Stream.of(
                Arguments.of("""
                        #...#
                        .....
                        .....
                        .....
                        #...#
                        """, 1),
                Arguments.of("""
                        .#...
                        ....#
                        .....
                        #....
                        ...#.
                        """, 1),
                Arguments.of("""
                        ..#..
                        .....
                        #...#
                        .....
                        ..#..
                        """, 1),
                Arguments.of("""
                        ....#..
                        .......
                        #......
                        .......
                        ......#
                        .......
                        ..#....
                        ##.#""", 1),
                Arguments.of("""
                        #..#..#
                        .......
                        .......
                        #..#..#
                        .......
                        .......
                        #..#..#
                        """, 6),
                Arguments.of("""
                        ..#....
                        ....#..
                        .#....#
                        ...#...
                        #....#.
                        ..#....
                        ....#..
                        """, 6),
                Arguments.of("""
                        #.###
                        .##.#
                        ##.##
                        .#.#.
                        .##.#
                        """, 5),
                Arguments.of("""
                        #######
                        #######
                        #######
                        #######
                        #######
                        #######
                        #######
                       """, 196)
        );
    }

    @ParameterizedTest
    @MethodSource
    void rotatedCases(String map, int expected) {
        assertEquals(expected, Day03.solve(map, true));
    }
}