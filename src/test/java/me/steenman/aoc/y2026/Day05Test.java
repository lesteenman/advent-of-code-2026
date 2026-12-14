package me.steenman.aoc.y2026;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class Day05Test {

    @Test
    void sumOfAllPossibleNumbers() {
        // Given
        String buttons = "[9] [*9] [/2] [1->9] [oct] [bksp]";
        Day05 day05 = new Day05(buttons);

        // When
        int sum = day05.sumOfAllPossibleNumbers(3);

        // Then
        assertThat(sum).isEqualTo(4268);
    }

    @Test
    void part2() {
        // Given
        String buttons = "[9] [*9] [/2] [1->9] [oct] [bksp]";
        Day05 day05 = new Day05(buttons);

        // When
        int sum = day05.sumOfAllPossibleNumbers(999);

        // Then
        assertThat(sum).isEqualTo(35332647);
    }

    public static Stream<Arguments> buttonTestCases() {
        return Stream.of(
                Arguments.of(0, new Day05.MicrowaveButton.NumberButton(3), 3),
                Arguments.of(0, new Day05.MicrowaveButton.MultiplyNumberButton(11), 0),
                Arguments.of(123, new Day05.MicrowaveButton.MultiplyNumberButton(11), 1353),
                Arguments.of(118, new Day05.MicrowaveButton.DivideNumberButton(7), 16),
                Arguments.of(16, new Day05.MicrowaveButton.DivideNumberButton(7), 2),
                Arguments.of(101, new Day05.MicrowaveButton.ReplaceNumberButton(1, 8), 808),
                Arguments.of(0, new Day05.MicrowaveButton.ReplaceNumberButton(0, 8), 8),
                Arguments.of(123, Day05.MicrowaveButton.OCTAL_BUTTON, 173),
                Arguments.of(173, Day05.MicrowaveButton.OCTAL_BUTTON, 255),
                Arguments.of(26, Day05.MicrowaveButton.BACKSPACE_BUTTON, 2),
                Arguments.of(2, Day05.MicrowaveButton.BACKSPACE_BUTTON, 0),
                Arguments.of(0, Day05.MicrowaveButton.BACKSPACE_BUTTON, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("buttonTestCases")
    void testButtons(int currentDisplay, Day05.MicrowaveButton button, int expectedResult) {
        assertThat(button.apply(currentDisplay)).isEqualTo(expectedResult);
    }

    public static Stream<Arguments> parseButtonTestCases() {
        return Stream.of(
                Arguments.of("[3]", new Day05.MicrowaveButton.NumberButton(3)),
                Arguments.of("[15]", new Day05.MicrowaveButton.NumberButton(15)),
                Arguments.of("[*3]", new Day05.MicrowaveButton.MultiplyNumberButton(3)),
                Arguments.of("[*11]", new Day05.MicrowaveButton.MultiplyNumberButton(11)),
                Arguments.of("[/7]", new Day05.MicrowaveButton.DivideNumberButton(7)),
                Arguments.of("[/78]", new Day05.MicrowaveButton.DivideNumberButton(78)),
                Arguments.of("[1->8]", new Day05.MicrowaveButton.ReplaceNumberButton(1, 8)),
                Arguments.of("[oct]", Day05.MicrowaveButton.OCTAL_BUTTON),
                Arguments.of("[bksp]", Day05.MicrowaveButton.BACKSPACE_BUTTON)
        );
    }

    @ParameterizedTest
    @MethodSource("parseButtonTestCases")
    void testParseButtons(String buttonRepresentation, Day05.MicrowaveButton expectedButton) {
        assertThat(Day05.MicrowaveButtonFactory.create(buttonRepresentation)).isEqualTo(expectedButton);
    }
}