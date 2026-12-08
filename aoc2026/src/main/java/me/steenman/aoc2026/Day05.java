package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day05 {

    private static final int MAX_NUMBER_OF_PRESSES = 3;

    private Set<Integer> possibleNumbers;
    private List<MicrowaveButton> buttonList;

    static void main() {
        final Day05 day05 = new Day05("[5] [*7] [*6] [1->9] [oct] [bksp] [9] [/2] [0->8]");
        int sum = day05.sumOfAllPossibleNumbers();
        log.info("Sum of all possible numbers: {}", sum);
    }

    public Day05(String buttons) {
        buttonList = parseButtons(buttons);
        possibleNumbers = new HashSet<>();
    }

    int sumOfAllPossibleNumbers() {
        possibleNumbers.clear();

        generatePossibleNumbers(0, MAX_NUMBER_OF_PRESSES);

        return possibleNumbers.stream().mapToInt(Integer::intValue).sum();
    }

    private void generatePossibleNumbers(int i, int pressesRemaining) {
        if (pressesRemaining == 0) {
            possibleNumbers.add(i);
            return;
        }

        for (MicrowaveButton button : buttonList) {
            generatePossibleNumbers(button.apply(i), pressesRemaining - 1);
        }
    }

    private List<MicrowaveButton> parseButtons(String buttons) {
        return Arrays.stream(buttons.split(" "))
                .map(MicrowaveButtonFactory::create)
                .toList();
    }

    interface MicrowaveButton {
        int apply(int currentDisplay);

        record NumberButton(int number) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return currentDisplay * 10 + number;
            }
        }

        record MultiplyNumberButton(int number) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return currentDisplay * number;
            }
        }

        record DivideNumberButton(int number) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return currentDisplay / number;
            }
        }

        record ReplaceNumberButton(int from, int to) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return Integer.parseInt(String.valueOf(currentDisplay).replaceAll(String.valueOf(from), String.valueOf(to)));
            }
        }

        OctalButton OCTAL_BUTTON = new OctalButton();

        class OctalButton implements MicrowaveButton {
            private OctalButton() {}

            @Override
            public int apply(int currentDisplay) {
                return Integer.parseInt(Integer.toOctalString(currentDisplay), 10);
            }
        }

        BackspaceButton BACKSPACE_BUTTON = new BackspaceButton();

        class BackspaceButton implements MicrowaveButton {
            private BackspaceButton() {}

            @Override
            public int apply(int currentDisplay) {
                return currentDisplay / 10;
            }
        }
    }

    static class MicrowaveButtonFactory {
        private static final Pattern NUMBER_PATTERN = Pattern.compile("\\[(\\d+)]");
        private static final Pattern MULTIPLY_PATTERN = Pattern.compile("\\[\\*(\\d+)]");
        private static final Pattern DIVIDE_PATTERN = Pattern.compile("\\[/(\\d+)]");
        private static final Pattern REPLACE_PATTERN = Pattern.compile("\\[(\\d+)->(\\d+)]");
        private static final String OCTAL_BUTTON = "[oct]";
        private static final String BACKSPACE_BUTTON = "[bksp]";

        public static MicrowaveButton create(String button) {
            if (OCTAL_BUTTON.equals(button)) {
                return MicrowaveButton.OCTAL_BUTTON;
            }

            if (BACKSPACE_BUTTON.equals(button)) {
                return MicrowaveButton.BACKSPACE_BUTTON;
            }

            Matcher numberMatcher = NUMBER_PATTERN.matcher(button);
            if (numberMatcher.matches()) {
                int val = Integer.parseInt(numberMatcher.group(1));
                return new MicrowaveButton.NumberButton(val);
            }

            Matcher multiplyMatcher = MULTIPLY_PATTERN.matcher(button);
            if (multiplyMatcher.matches()) {
                int val = Integer.parseInt(multiplyMatcher.group(1));
                return new MicrowaveButton.MultiplyNumberButton(val);
            }

            Matcher divideMatcher = DIVIDE_PATTERN.matcher(button);
            if (divideMatcher.matches()) {
                int val = Integer.parseInt(divideMatcher.group(1));
                return new MicrowaveButton.DivideNumberButton(val);
            }

            Matcher replaceMatcher = REPLACE_PATTERN.matcher(button);
            if (replaceMatcher.matches()) {
                int val = Integer.parseInt(replaceMatcher.group(1));
                int newVal = Integer.parseInt(replaceMatcher.group(2));
                return new MicrowaveButton.ReplaceNumberButton(val, newVal);
            }

            throw new UnsupportedOperationException("Unknown button: " + button);
        }
    }
}
