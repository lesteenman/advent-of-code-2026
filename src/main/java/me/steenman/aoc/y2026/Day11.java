package me.steenman.aoc.y2026;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc.util.FileUtils;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day11 {

    private static final Pattern ACC_ADD_PATTERN = Pattern.compile("^acc = acc \\+ (-?\\d+).*");
    private static final Pattern ACC_SUB_PATTERN = Pattern.compile("^acc = (-?\\d+) - acc.*");
    private static final Pattern ACC_IF_PATTERN = Pattern.compile(".*if acc ([<>]) (-?\\d+)$");

    private long estimatedMaxLocationIds;
    private long currentlyFoundLocationIds;

    static void main() {
        String instructions = FileUtils.readInputAsString("2026/day11");

        Day11 day11 = new Day11();

        long locationIdPart1 = day11.resolveLocationId(instructions, 2026);
        log.info("Location ID Part 1: {}", locationIdPart1);

        long possibleLocationIdCount = day11.countPossibleLocationIdsBfsRangeAlgorithm(instructions, 2026);
        log.info("Possible Location IDs: {}", possibleLocationIdCount);
    }

    public long resolveLocationId(String instructions, int itemNumber) {
        final AtomicLong acc = new AtomicLong(itemNumber);
        instructions.lines().map(Day11::createInstruction).forEach(i -> i.accept(acc));
        return acc.get();
    }

    /**
     * Part 2 - assumes the machinery takes a location id and returns the item id stored there.
     * So, we need to start with the item number, and resolve the possible locations it could've come from.
     * <br>
     * Note: this is not actually part 2 - this is a more extended version which returns the location id's themselves.
     * For our actual input, we run out of heap space somewhere halfway down the list.
     *
     * @deprecated use {@link #countPossibleLocationIdsDfsAlgorithm(String, long)} instead for part 2.
     */
    public Set<Long> resolvePossibleLocationIds(String input, long itemNumber) {
        List<AccumulatorInstruction> instructions = input.lines().map(Day11::createInstruction).toList();

        LongSet possibleLocationIds = new LongOpenHashSet(20_000_000);
        possibleLocationIds.add(itemNumber);

        LongSet nextSet = new LongOpenHashSet(20_000_000);
        LongSet temp;

        int i = instructions.size();
        for (AccumulatorInstruction instruction : instructions.reversed()) {
            log.info("Processing instruction: {}={} (solution space = {})", i, instruction, possibleLocationIds.size());
            log.debug("solution space: {}", possibleLocationIds);
            i--;

            for (long locationId : possibleLocationIds) {
                instruction.getPossiblePrecursors(locationId, nextSet::add);
            }

            log.debug("{} => '{}' => {}", possibleLocationIds, instruction, nextSet);
            temp = possibleLocationIds;
            possibleLocationIds = nextSet;
            nextSet = temp;
            nextSet.clear();
        }

        return new HashSet<>(possibleLocationIds);
    }

    private record CandidateRange(long min, long max) {
        CandidateRange {
            if (min > max) {
                throw new IllegalArgumentException("Min must be less than or equal to max");
            }
        }

        public boolean isAdjecent(CandidateRange other) {
            return other.min == max + 1 || other.max == min - 1;
        }

        public CandidateRange merge(CandidateRange other) {
            return new CandidateRange(Math.min(min, other.min), Math.max(max, other.max));
        }

        @Override
        public String toString() {
            return String.format("%d-%d", min, max);
        }

        public long numbersInRange() {
            return max - min + 1;
        }
    }

    public long countPossibleLocationIdsBfsRangeAlgorithm(String input, int itemNumber) {
        List<AccumulatorInstruction> instructions = input.lines().map(Day11::createInstruction).toList();

        List<CandidateRange> possibleLocationIds = new ArrayList<>();
        possibleLocationIds.add(new CandidateRange(itemNumber, itemNumber));

        List<CandidateRange> nextSet = new ArrayList<>();
        List<CandidateRange> temp;

        int i = instructions.size();
        for (AccumulatorInstruction instruction : instructions.reversed()) {
            log.info("Processing instruction: {}={} (solution space = {})", i, instruction, possibleLocationIds.size());
//            log.debug("solution space: {}", possibleLocationIds);
            i--;

            for (CandidateRange range : possibleLocationIds) {
                instruction.getPossiblePrecursors(range, nextSet::add);
            }

            temp = possibleLocationIds;
            possibleLocationIds = nextSet;
            nextSet = temp;
            nextSet.clear();

            possibleLocationIds.sort(Comparator.comparingLong(CandidateRange::min));
            for (int j = 0; j < possibleLocationIds.size() - 1; j++) {
                CandidateRange range = possibleLocationIds.get(j);
                CandidateRange nextRange = possibleLocationIds.get(j + 1);
                if (range.max >= nextRange.min) throw new IllegalStateException("Ranges should never overlap");
                if (range.isAdjecent(nextRange)) {
                    possibleLocationIds.set(j, range.merge(nextRange));
                    possibleLocationIds.remove(j + 1);
                    j--;
                }
            }
        }

        return possibleLocationIds.stream().map(CandidateRange::numbersInRange).mapToLong(Long::longValue).sum();
    }

    public long countPossibleLocationIdsDfsAlgorithm(String input, long itemNumber) {
        List<AccumulatorInstruction> instructions = input.lines().map(Day11::createInstruction).toList();
        final AccumulatorInstruction[] instructionArray = new AccumulatorInstruction[instructions.size()];
        instructions.toArray(instructionArray);

//        estimatedMaxLocationIds = (long) Math.pow(2, instructions.stream().filter(i -> i.getCondition() != null).count());
//        currentlyFoundLocationIds = 0;

        return countDepthFirst(instructionArray, instructionArray.length - 1, itemNumber);
    }

    private long countDepthFirst(AccumulatorInstruction [] instructions, int instructionIndex, long input) {
        if (instructionIndex < 0) {
//            currentlyFoundLocationIds += 1;
//            if (currentlyFoundLocationIds % 100_000_000 == 0) {
//                log.info("Currently found location ids: {}% ({} / {})", currentlyFoundLocationIds * 100 / estimatedMaxLocationIds, currentlyFoundLocationIds, estimatedMaxLocationIds);
//            }
            return 1;
        }

        AccumulatorInstruction instruction = instructions[instructionIndex];

        long possibleLocationIdCount = 0;

        long original = instruction.applyReverse(input);
        AccumulatorCondition condition = instruction.getCondition();
        if (condition == null || condition.matches(original)) {
            possibleLocationIdCount += countDepthFirst(instructions, instructionIndex - 1, original);
        }

        if (condition != null && condition.matchesInverse(input)) {
            possibleLocationIdCount += countDepthFirst(instructions, instructionIndex - 1, input);
        }

        return possibleLocationIdCount;
    }

    private static AccumulatorInstruction createInstruction(String line) {
        AccumulatorCondition condition = null;

        Matcher conditionalMatcher = ACC_IF_PATTERN.matcher(line);
        if (conditionalMatcher.matches()) {
            String conditional = conditionalMatcher.group(1);
            long conditionValue = Long.parseLong(conditionalMatcher.group(2));
            condition = new AccumulatorCondition(conditional.equals(">"), conditionValue);
        }

        Matcher addMatcher = ACC_ADD_PATTERN.matcher(line);
        if (addMatcher.matches()) {
            long value = Long.parseLong(addMatcher.group(1));
            return new AdditionInstruction(value, condition);
        }

        Matcher subMatcher = ACC_SUB_PATTERN.matcher(line);
        if (subMatcher.matches()) {
            long value = Long.parseLong(subMatcher.group(1));
            return new SubstractionInstruction(value, condition);
        }

        throw new IllegalArgumentException("Invalid instruction: " + line);
    }

    private record AccumulatorCondition(boolean greater, long value) {
        public boolean matches(long accumulator) {
            return greater ? accumulator > value : accumulator < value;
        }

        public CandidateRange matchingRange(CandidateRange range) {
            if (matches(range.min) && matches(range.max)) return range;

            // If greater, it matches if the given value > than the condition value.
            // So return the part of the range that does.
            return greater ? new CandidateRange(value + 1, range.max) : new CandidateRange(range.min, value - 1);
        }

        public boolean matchesInverse(long accumulator) {
            return greater ? accumulator <= value : accumulator >= value;
        }

        public CandidateRange inverseMatchingRange(CandidateRange range) {
            if (matchesInverse(range.min) && matchesInverse(range.max)) return range;

            // If greater, it matches if the given value <= than the condition value.
            // So return the part of the range that does.
            return greater ? new CandidateRange(range.min, value) : new CandidateRange(value, range.max);
        }
    }

    private abstract static class AccumulatorInstruction implements Consumer<AtomicLong>, Function<Long, Long> {
        @Getter
        protected final @Nullable AccumulatorCondition condition;

        private AccumulatorInstruction(@Nullable AccumulatorCondition condition) {
            this.condition = condition;
        }

        public void getPossiblePrecursors(long updated, LongConsumer sink) {
            // # if condition is not null, then:
            // original = updated - value # only valid if condition.matches(original)
            // original = updated # only valid if condition.matchesInverse(updated)

            long original = applyReverse(updated);
            if (condition == null || condition.matches(original)) {
                sink.accept(original);
            }
            if (condition != null && condition.matchesInverse(updated)) {
                sink.accept(updated);
            }
        }

        public void getPossiblePrecursors(CandidateRange updated, Consumer<CandidateRange> sink) {
            // # if condition is not null, then:
            // original = updated - value # only valid if condition.matches(original)
            // original = updated # only valid if condition.matchesInverse(updated)

            CandidateRange original = applyReverse(updated);

            if (condition == null) {
                // Simple case: apply straight up to the entire range
                sink.accept(original);
                return;
            }

            if (condition.matches(original.min) || condition.matches(original.max)) {
                sink.accept(condition.matchingRange(original));
            }

            if (condition.matchesInverse(updated.min) || condition.matchesInverse(updated.max)) {
                sink.accept(condition.inverseMatchingRange(updated));
            }
        }

        public abstract long applyReverse(long updated);

        public abstract CandidateRange applyReverse(CandidateRange updated);
    }

    private static final class AdditionInstruction extends AccumulatorInstruction {

        private final long value;

        private AdditionInstruction(long value, @Nullable AccumulatorCondition condition) {
            super(condition);
            this.value = value;
        }

        @Override
        public void accept(AtomicLong accumulator) {
            accumulator.updateAndGet(this::apply);
        }

        @Override
        public Long apply(Long a) {
            if (condition != null && !condition.matches(a)) return a;
            return value + a;
        }

        @Override
        public long applyReverse(long updated) {
            // acc = acc + value <condition>?
            // # means
            // updated = original + value
            // original = updated - value

            return updated - value;
        }

        @Override
        public CandidateRange applyReverse(CandidateRange updated) {
            // acc = acc + value <condition>?
            // # means
            // updated = original + value
            // original = updated - value

            return new CandidateRange(updated.min - value, updated.max - value);
        }
    }

    private static final class SubstractionInstruction extends AccumulatorInstruction {

        private final long value;

        private SubstractionInstruction(long value, @Nullable AccumulatorCondition condition) {
            super(condition);
            this.value = value;
        }

        @Override
        public void accept(AtomicLong accumulator) {
            accumulator.updateAndGet(this::apply);
        }

        @Override
        public Long apply(Long a) {
            if (condition != null && !condition.matches(a)) return a;
            return value - a;
        }

        @Override
        public long applyReverse(long updated) {
            // acc = value - acc <condition>?
            // # means
            // updated = value - original
            // updated - value = -original
            // original = value - updated

            return value - updated;
        }

        @Override
        public CandidateRange applyReverse(CandidateRange updated) {
            // acc = value - acc <condition>?
            // # means
            // updated = value - original
            // updated - value = -original
            // original = value - updated

            long original1 = value - updated.min;
            long original2 = value - updated.max;
            return new CandidateRange(Math.min(original1, original2), Math.max(original1, original2));
        }
    }
}
