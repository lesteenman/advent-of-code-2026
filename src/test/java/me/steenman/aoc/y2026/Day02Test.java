package me.steenman.aoc.y2026;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day02Test {

    static Stream<Arguments> example01() {
        return Stream.of(
                Arguments.of("roygbv", 11),
                Arguments.of("vbgyor", 30),
                Arguments.of("vvvvvv", 35)
        );
    }

    @ParameterizedTest
    @MethodSource("example01")
    void example01(String program, int distance) {
        Day02 day = new Day02();

        assertThat(day.performUnmodifiedProgram(program)).isEqualTo(distance);
    }

    static Stream<Arguments> example02() {
        return Stream.of(
                Arguments.of("vrvbvg", 33),
                Arguments.of("groovyyoyo", 55),
                Arguments.of("roygbvroygbvroygbv", 103)
        );
    }

    @ParameterizedTest
    @MethodSource
    void example02(String program, int distance) {
        Day02 day = new Day02();
        assertThat(day.performMaximizedProgram(program)).isEqualTo(distance);
    }
}