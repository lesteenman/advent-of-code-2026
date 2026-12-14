package me.steenman.aoc.y2026;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day12Test {

    @Test
    void testPart1NoRecursiveExpansion() {
        // Given
        String testInput = """
                Room "T":
                
                92tt9
                2929t
                TTt2T
                ttt29
                99t9t
                
                ##.##
                ##..#
                ..#..
                #...#
                ##.##
                
                
                Room "t":
                
                t9tt9
                9t2tt
                t9t9t
                tt22t
                9tt29
                
                ##.##
                ##..#
                ..#..
                #..##
                ##.##
                
                
                Room "9":
                
                92229
                ttt9t
                t2ttt
                t9t29
                9tt9t
                
                ##.##
                ###.#
                ..#..
                #.###
                ##.##
                
                
                Room "2":
                
                92299
                222t2
                222t2
                9t222
                29229
                
                ##.##
                #..##
                ..#..
                ##..#
                ##.##
                """;
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(0, 'T');

        // Then
        assertThat(steps).isEqualTo(6);
    }

    @Test
    void testPart1Mundane() {
        // Given
        String testInput = """
                Room "T":
                
                92tt9
                2929t
                TTt2T
                ttt29
                99t9t
                
                ##.##
                ##..#
                ..#..
                #...#
                ##.##
                
                
                Room "t":
                
                t9tt9
                9t2tt
                t9t9t
                tt22t
                9tt29
                
                ##.##
                ##..#
                ..#..
                #..##
                ##.##
                
                
                Room "9":
                
                92229
                ttt9t
                t2ttt
                t9t29
                9tt9t
                
                ##.##
                ###.#
                ..#..
                #.###
                ##.##
                
                
                Room "2":
                
                92299
                222t2
                222t2
                9t222
                29229
                
                ##.##
                #..##
                ..#..
                ##..#
                ##.##
                """;
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(1, 'T');

        // Then
        assertThat(steps).isEqualTo(40);
    }

    @Test
    void testPart1Recursive() {
        // Given
        String testInput = """
                Room "T":
                
                92tt9
                2929t
                TTt2T
                ttt29
                99t9t
                
                ##.##
                ##..#
                ..#..
                #...#
                ##.##
                
                
                Room "t":
                
                t9tt9
                9t2tt
                t9t9t
                tt22t
                9tt29
                
                ##.##
                ##..#
                ..#..
                #..##
                ##.##
                
                
                Room "9":
                
                92229
                ttt9t
                t2ttt
                t9t29
                9tt9t
                
                ##.##
                ###.#
                ..#..
                #.###
                ##.##
                
                
                Room "2":
                
                92299
                222t2
                222t2
                9t222
                29229
                
                ##.##
                #..##
                ..#..
                ##..#
                ##.##
                """;
        final Day12 day12 = Day12.fromInput(testInput);

        // When
        long steps = day12.getFewestStepsToTraverse(9, 'T');

        // Then
        assertThat(steps).isEqualTo(19472200);
    }

}