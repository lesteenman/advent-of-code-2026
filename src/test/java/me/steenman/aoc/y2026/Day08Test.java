package me.steenman.aoc.y2026;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day08Test {

    static Stream<Arguments> testDay08() {
        return Stream.of(
                Arguments.of(1, 5, "abcde"),
                Arguments.of(2, 4, "bcde"),
                Arguments.of(2, 6, "bcdeac"),
                Arguments.of(5, 5, "eacbe"),
                Arguments.of(20, 5, "ecdeb"),
                Arguments.of(60, 8, "dceacbed")
        );
    }

    @ParameterizedTest
    @MethodSource
    void testDay08(int passwordStart, int passwordLength, String expected) {
        // Given
        Day08 day08 = new Day08();

        // When
        String password = day08.getPassword("abcde", passwordStart, passwordLength);

        // Then
        assertThat(password).isEqualToIgnoringWhitespace(expected);
    }

    @Test
    void testDay08Step2() {
        // Given
        Day08 day08 = new Day08();

        // When
        String password = day08.getPassword("abcde", 60 + 100000000000000L, 8);

        // Then
        assertThat(password).isEqualToIgnoringWhitespace("edebcaac");
    }

    @ParameterizedTest
    @ValueSource(longs = {60 + 100000L, 60 + 100000000L, 60 + 100000000000L, 60 + 100000000000000L})
    void testDay08Performance(long passwordStart) {
        // Given
        Day08 day08 = new Day08();

        // When
        String password = day08.getPassword("abcde", passwordStart, 8);

        // Then
        assertThat(password).isNotEmpty();
    }
}