package me.steenman.aoc2026;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day07Test {

    static Stream<Arguments> exampleInstructions() {
        return Stream.of(
                Arguments.of("SHOVEL", new Coordinate(10185, 13797)),
                Arguments.of("A", new Coordinate(10606, 13707)),
                Arguments.of("C", new Coordinate(10410, 13777)),
                Arguments.of("H", new Coordinate(10384, 13883))
                );
    }

    @MethodSource
    @ParameterizedTest
    void exampleInstructions(String subject, Coordinate expected) {
        // Given
        String instructions = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                Z is +0,-0 from X
                G is +5,-5 from E
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
                """;

        // When
        Day07 day07 = Day07.from(instructions);

        // Then
        assertThat(day07.findWithSimpleResolution(subject)).isEqualTo(expected);
        assertThat(day07.findWithGausJordanElimination(subject)).isEqualTo(expected);
    }

    @Test
    void testUnclearInstructions() {
        // Given
        String instructions = """
                A is at 10,20
                B is +4,+2 from C
                C is between A and B
                """;

        // When
        Day07 day07 = Day07.from(instructions);

        // Then
        assertThat(day07.findWithGausJordanElimination("A")).isEqualTo(new Coordinate(10, 20));
        assertThat(day07.findWithGausJordanElimination("B")).isEqualTo(new Coordinate(18, 24));
        assertThat(day07.findWithGausJordanElimination("C")).isEqualTo(new Coordinate(14, 22));
    }

     static Stream<Arguments> instructionFactory() {
        return Stream.of(
                Arguments.of("A is at 10606,13707", new Day07.ExactInstruction("A", new Coordinate(10606, 13707))),
                Arguments.of("B is +17,-161 from A", new Day07.RelativeInstruction("B", new Coordinate(17, -161), "A")),
                Arguments.of("C is -91,+60 from D", new Day07.RelativeInstruction("C", new Coordinate(-91, 60), "D")),
                Arguments.of("E is at 10379,13888", new Day07.ExactInstruction("E", new Coordinate(10379, 13888))),
                Arguments.of("G is +0,-0 from H", new Day07.RelativeInstruction("G", new Coordinate(0, 0), "H")),
                Arguments.of("SHOVEL is between F and C", new Day07.BetweenInstruction("SHOVEL", "F", "C")),
                Arguments.of("F is at 9960,13817", new Day07.ExactInstruction("F", new Coordinate(9960, 13817))),
                Arguments.of("D is between E and B", new Day07.BetweenInstruction("D", "E", "B"))
        );
    }

    @ParameterizedTest
    @MethodSource
    void instructionFactory(String instruction, Day07.Instruction expected) {
        assertThat(Day07.InstructionFactory.create(instruction)).isEqualTo(expected);
    }
}