package me.steenman.aoc.y2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc.util.FileUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day05 {

    private static final int MAX_DISPLAY_LENGTH = 4;

    private List<MicrowaveButton> buttonList;

    static void main() {
        final Day05 day05 = new Day05(FileUtils.readInput(2026, 5).trim());
        log.info("Part 1 - sum of numbers reachable in at most 3 presses: {}", day05.sumOfAllPossibleNumbers(3));
        log.info("Part 2 - sum of numbers reachable in any number of presses: {}", day05.sumOfAllPossibleNumbers(Integer.MAX_VALUE));
    }

    public Day05(String buttons) {
        buttonList = parseButtons(buttons);
    }

    int sumOfAllPossibleNumbers(int maxNumberOfPresses) {
        // Breadth-first: the first time a number is seen is always with the fewest presses,
        // so it never needs revisiting.
        Set<Integer> seen = new HashSet<>(Set.of(0));
        List<Integer> candidates = List.of(0);

        for (int presses = 0; presses < maxNumberOfPresses && !candidates.isEmpty(); presses++) {
            Set<Integer> nextCandidates = new HashSet<>();
            for (int candidate : candidates) {
                for (MicrowaveButton button : buttonList) {
                    int newNumber = button.apply(candidate);
                    if (String.valueOf(newNumber).length() > MAX_DISPLAY_LENGTH) continue;

                    // Only numbers never seen before join the next round; this also ends the search
                    if (seen.add(newNumber)) {
                        nextCandidates.add(newNumber);
                    }
                }
            }
            candidates = new ArrayList<>(nextCandidates);
        }

        return seen.stream().mapToInt(Integer::intValue).sum();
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
