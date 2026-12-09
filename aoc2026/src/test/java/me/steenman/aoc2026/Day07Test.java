package me.steenman.aoc2026;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day07Test {

    private Day07 day07;

    @BeforeEach
    void setUp() {
        day07 = new Day07();
    }

    @Test
    void exampleInstructions() {
        // Given
        String instructions = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
                """;

        // When
        Coordinate coordinate = day07.findShovel(instructions);

        // Then
        assertThat(coordinate).isEqualTo(new Coordinate(10185, 13797));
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