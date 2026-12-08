package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class Day05 {

    private static final int MAX_DISPLAY_LENGTH = 4;

    private Set<Integer> possibleNumbers;
    private List<MicrowaveButton> buttonList;

    static void main() {
        final Day05 day05 = new Day05("[5] [*7] [*6] [1->9] [oct] [bksp] [9] [/2] [0->8]");
        int sum = day05.sumOfAllPossibleNumbers(4);
        log.info("Sum of all possible numbers: {}", sum);
    }

    public Day05(String buttons) {
        buttonList = parseButtons(buttons);
        possibleNumbers = new HashSet<>();
    }

    int sumOfAllPossibleNumbers(int maxNumberOfPresses) {
        possibleNumbers.clear();

        generatePossibleNumbers(0, maxNumberOfPresses, List.of());

        return possibleNumbers.stream().mapToInt(Integer::intValue).sum();
    }

    private void generatePossibleNumbers(int i, int pressesRemaining, List<MicrowaveButton> buttonsPressed) {
        if (pressesRemaining == 0) return;

        for (MicrowaveButton button : buttonList) {
            int newNumber = button.apply(i);
            if (String.valueOf(newNumber).length() > MAX_DISPLAY_LENGTH) continue;

            // We can skip; Since this number was already explored before.
            if (possibleNumbers.contains(newNumber)) continue;
            possibleNumbers.add(newNumber);

            List<MicrowaveButton> newButtonsPressed = new ArrayList<>(buttonsPressed);
            newButtonsPressed.add(button);

            // log.debug("Generated unique number {} with {}", newNumber, newButtonsPressed.stream().map(MicrowaveButton::toString).collect(Collectors.joining(" ")));

            generatePossibleNumbers(newNumber, pressesRemaining - 1, newButtonsPressed);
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
                int i = currentDisplay * 10 + number;
                if (String.valueOf(i).length() > MAX_DISPLAY_LENGTH) return currentDisplay;

                return i;
            }

            @Override
            public String toString() {
                return "[%d]".formatted(number);
            }
        }

        record MultiplyNumberButton(int number) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                int i = currentDisplay * number;
//                if (String.valueOf(i).length() > MAX_DISPLAY_LENGTH) return currentDisplay;
                return i;
            }

            @Override
            public String toString() {
                return "[*%d]".formatted(number);
            }
        }

        record DivideNumberButton(int number) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return currentDisplay / number;
            }

            @Override
            public String toString() {
                return "[/%d]".formatted(number);
            }
        }

        record ReplaceNumberButton(int from, int to) implements MicrowaveButton {
            @Override
            public int apply(int currentDisplay) {
                return Integer.parseInt(String.valueOf(currentDisplay).replaceAll(String.valueOf(from), String.valueOf(to)));
            }

            @Override
            public String toString() {
                return "[%d->%d]".formatted(from, to);
            }
        }

        OctalButton OCTAL_BUTTON = new OctalButton();

        class OctalButton implements MicrowaveButton {
            private OctalButton() {}

            @Override
            public int apply(int currentDisplay) {
                int i = Integer.parseInt(Integer.toOctalString(currentDisplay), 10);
//                if (String.valueOf(i).length() > MAX_DISPLAY_LENGTH) return currentDisplay;
                return i;
            }

            @Override
            public String toString() {
                return "[oct]";
            }
        }

        BackspaceButton BACKSPACE_BUTTON = new BackspaceButton();

        class BackspaceButton implements MicrowaveButton {
            private BackspaceButton() {}

            @Override
            public int apply(int currentDisplay) {
                return currentDisplay / 10;
            }

            @Override
            public String toString() {
                return "[bksp]";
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
