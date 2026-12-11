package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.util.FileUtils;

import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day11 {

    private static final Pattern ACC_ADD_PATTERN = Pattern.compile("^acc = acc \\+ (-?\\d+).*");
    private static final Pattern ACC_SUB_PATTERN = Pattern.compile("^acc = (-?\\d+) - acc.*");
    private static final Pattern ACC_IF_PATTERN = Pattern.compile(".*if acc ([<>]) (-?\\d+)$");

    static void main() {
        String instructions = FileUtils.readInputAsString("day11");

        Day11 day11 = new Day11();

        long locationIdPart1 = day11.resolveLocationId(instructions, 2026);
        log.info("Location ID Part 1: {}", locationIdPart1);
    }

    public long resolveLocationId(String instructions, int itemNumber) {
        final AtomicLong acc = new AtomicLong(itemNumber);

        instructions.lines().forEach(instruction -> {
            Matcher conditionalMatcher = ACC_IF_PATTERN.matcher(instruction);
            if (conditionalMatcher.matches()) {
                String condition = conditionalMatcher.group(1);
                long conditionValue = Long.parseLong(conditionalMatcher.group(2));
                if (condition.equals(">")) {
                    if (acc.get() <= conditionValue) return;
                } else {
                    if (acc.get() >= conditionValue) return;
                }
            }

            Matcher addMatcher = ACC_ADD_PATTERN.matcher(instruction);
            if (addMatcher.matches()) {
                long addValue = Long.parseLong(addMatcher.group(1));
                acc.updateAndGet(a -> a + addValue);
                return;
            }

            Matcher subMatcher = ACC_SUB_PATTERN.matcher(instruction);
            if (subMatcher.matches()) {
                long subValue = Long.parseLong(subMatcher.group(1));
                acc.updateAndGet(a -> subValue - a);
                return;
            }

            throw new IllegalStateException("Unknown instruction: " + instruction);
        });

        return acc.get();
    }
}
