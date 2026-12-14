package me.steenman.aoc.y2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc.util.FileUtils;

import java.util.List;

@Slf4j
public class Day08 {

    static void main() {
        // input.txt holds two lines: the seed, then the password start position
        List<String> input = FileUtils.readInput(2026, 8).lines().toList();
        String seed = input.get(0).trim();
        long passwordStart = Long.parseLong(input.get(1).trim());

        Day08 day08 = new Day08();

        String step1Password = day08.getPassword(seed, passwordStart, 16);
        log.info("Step 1 password: {}", step1Password);

        String step2Password = day08.getPassword(seed, 100000000000000L + passwordStart, 16);
        log.info("Step 2 password: {}", step2Password);
    }

    public String getPassword(String seed, long passwordStart, int passwordLength) {
        PasswordGenerator passwordGenerator = new PasswordGenerator(seed);
        return passwordGenerator.generate(passwordStart, passwordLength);
    }

    private static class PasswordGenerator {
        private final StringBuilder currentState;
        private int generationLength;
        private int generationOffset;
        private int generationRound;

        public PasswordGenerator(String currentState) {
            this.currentState = new StringBuilder(currentState);
            this.generationOffset = 0;
            this.generationLength = 1;
            this.generationRound = 0;
        }

        public String generate(long start, int requiredLength) {
            log.info("Starting with {}", currentState);

            StringBuilder passwordBuilder = new StringBuilder();

            // First, we see if the original seed already contains a part of the requirements
            if (start <= currentState.length()) {
                String prefixPart = currentState.substring(Math.toIntExact(start) - 1, Math.min(Math.toIntExact(start) + requiredLength, currentState.length()));
                passwordBuilder.append(prefixPart);
            }
            if (passwordBuilder.length() >= requiredLength) {
                log.info("Seed already contained the entire password");
                return passwordBuilder.toString();
            }

            long virtualPointer = currentState.length();

            int windowStart = 0;
            int windowEnd = 0;
            int windowLength = 1;
            int activePointer = 0;

            int step = 1;
            // Start out with bigger jumps, don't walk through each virtual pointer position 1 by 1
            while (virtualPointer + windowLength < start) {
                // Increment the virtual pointer
                virtualPointer += windowLength;

                // Move and resize the window
                windowStart += 1;
                windowEnd += 2;
                windowLength += 1;
                activePointer = windowEnd;
                step += 1;

                while (windowEnd >= currentState.length()) {
                    runGenerationRound();
                }
            }

            while (true) {
                if (virtualPointer >= start - 1) {
                    char charAtPointer = currentState.charAt(activePointer);
                    passwordBuilder.append(charAtPointer);
                    if (passwordBuilder.length() >= requiredLength) {
                        log.info("Found the password after {} steps and {} actual generations. Final state length: {}", step, generationRound, currentState.length());
                        return passwordBuilder.toString();
                    }
                }

                activePointer -= 1;
                if (activePointer < windowStart) {
                    // Move the window
                    windowStart += 1;
                    windowEnd += 2;
                    windowLength += 1;
                    activePointer = windowEnd;
                    step += 1;

                    while (windowEnd >= currentState.length()) {
                        runGenerationRound();
                    }
                }

                virtualPointer += 1;
            }
        }

        private void runGenerationRound() {
            generationRound += 1;
            for (int i = generationOffset + generationLength - 1; i >= generationOffset; i--) {
                currentState.append(currentState.charAt(i));
            }

            generationOffset += 1;
            generationLength += 1;
        }
    }
}
