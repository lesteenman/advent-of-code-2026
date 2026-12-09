package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.util.FileUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day07 {

    static void main(String[] args) {
        String input = FileUtils.readInputAsString("day07");
        final Day07 day = new Day07();

        log.info("The shovel is at {}", day.findShovel(input));
    }

    public Coordinate findShovel(String instructions) {
        Solver solver = Solver.from(instructions);
        return solver.resolve("SHOVEL");
    }

    private static class Solver {
        private final Map<String, Instruction> instructions;
        private final Map<String, Coordinate> resolvedCoordinates;

        private Solver(Map<String, Instruction> instructions) {
            this.instructions = instructions;
            this.resolvedCoordinates = new HashMap<>();
        }

        public static Solver from(String instructions) {
            Map<String, Instruction> instructionMap = new HashMap<>();

            instructions.lines()
                    .map(Day07.InstructionFactory::create)
                    .forEach(i -> instructionMap.put(i.subject(), i));

            return new Solver(instructionMap);
        }

        private Coordinate resolve(String subject) {
            if (resolvedCoordinates.containsKey(subject)) {
                return resolvedCoordinates.get(subject);
            }

            Instruction instruction = instructions.get(subject);

            return switch (instruction) {
                case ExactInstruction e -> {
                    resolvedCoordinates.put(subject, e.coordinate());
                    yield e.coordinate();
                }
                case RelativeInstruction r -> {
                    Coordinate other = resolve(r.other());
                    Coordinate resolved = other.add(r.relativeOffset());
                    resolvedCoordinates.put(subject, resolved);
                    yield resolved;
                }
                case BetweenInstruction b -> {
                    Coordinate other1 = resolve(b.other1());
                    Coordinate other2 = resolve(b.other2());

                    int x = other1.x() + (other2.x() - other1.x()) / 2;
                    int y = other1.y() + (other2.y() - other1.y()) / 2;

                    Coordinate resolved = new Coordinate(x, y);
                    resolvedCoordinates.put(subject, resolved);

                    yield resolved;
                }
            };
        }
    }

    public sealed interface Instruction permits ExactInstruction, RelativeInstruction, BetweenInstruction {
        String subject();
    }

    public record ExactInstruction(String subject, Coordinate coordinate) implements Instruction { }
    public record RelativeInstruction(String subject, Coordinate relativeOffset, String other) implements Instruction { }
    public record BetweenInstruction(String subject, String other1, String other2) implements Instruction { }

    public static class InstructionFactory {
        private static final Pattern PATTERN_EXACT_COORDINATES = Pattern.compile("(\\w+) is at (\\d+),(\\d+)");
        private static final Pattern PATTERN_RELATIVE_COORDINATES = Pattern.compile("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)");
        private static final Pattern PATTERN_BETWEEN = Pattern.compile("(\\w+) is between (\\w+) and (\\w+)");

        public static Instruction create(String instruction) {
            Matcher matcher = PATTERN_EXACT_COORDINATES.matcher(instruction);
            if (matcher.matches()) {
                return new ExactInstruction(
                        matcher.group(1),
                        new Coordinate(Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3)))
                );
            }

            matcher = PATTERN_RELATIVE_COORDINATES.matcher(instruction);
            if (matcher.matches()) {
                return new RelativeInstruction(
                        matcher.group(1),
                        new Coordinate(Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(3))),
                        matcher.group(4)
                );
            }

            matcher = PATTERN_BETWEEN.matcher(instruction);
            if (matcher.matches()) {
                return new BetweenInstruction(
                        matcher.group(1),
                        matcher.group(2),
                        matcher.group(3)
                );
            }

            throw new IllegalArgumentException("Invalid instruction: " + instruction);
        }
    }
}
