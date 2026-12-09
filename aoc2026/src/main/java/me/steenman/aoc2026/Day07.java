package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.util.FileUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class Day07 {

    private Solver solver;

    private Day07(Solver solver) {
        this.solver = solver;
    }

    public static Day07 from(String instructions) {
        return new Day07(Solver.from(instructions));
    }

    static void main() {
        String input = FileUtils.readInputAsString("day07");
        final Day07 day = Day07.from(input);

        log.info("The shovel is at {}", day.findWithGausJordanElimination("SHOVEL"));
        log.info("The X is at {}", day.findWithGausJordanElimination("X"));
    }

    public Coordinate findWithSimpleResolution(String subject) {
        Set<String> tracking = new HashSet<>();
        try {
            return solver.resolve(subject, tracking);
        } catch (Solver.CircularResolutionError e) {
            throw new IllegalStateException("Got a circular resolution - not solvable", e);
        }
    }

    public Coordinate findWithGausJordanElimination(String subject) {
        Fraction[][] xMatrix = prepareMatrix(Coordinate::x);
        Fraction[][] yMatrix = prepareMatrix(Coordinate::y);

        log.info("Starting with X matrix");
        for (Fraction[] fractions : xMatrix) {
            log.info("{}", Arrays.stream(fractions).map(Fraction::toString).collect(Collectors.joining(", ")));
        }
        matrixElimination(xMatrix);

        log.info("Starting with Y matrix");
        for (Fraction[] fractions : yMatrix) {
            log.info("{}", Arrays.stream(fractions).map(Fraction::toString).collect(Collectors.joining(", ")));
        }
        matrixElimination(yMatrix);

        BigDecimal x = null, y = null;
        int variableIndex = solver.getVariableIndex(subject);

        log.info("And now we should be looking at line: {} and {}", xMatrix[variableIndex], yMatrix[variableIndex]);

        for (int i = 0; i < xMatrix.length; i++) {
            if (xMatrix[i][variableIndex].equals(Fraction.ONE)) {
                x = xMatrix[i][solver.getVariableCount()].toBigDecimal();
            }

            if (yMatrix[i][variableIndex].equals(Fraction.ONE)) {
                y = yMatrix[i][solver.getVariableCount()].toBigDecimal();
            }
        }

        log.info("Found x: {} and y: {}", x, y);
        if (x == null || y == null) {
            throw new IllegalStateException("Could not find x and y");
        }

        return new Coordinate(x.intValue(), y.intValue());
    }

    private void matrixElimination(Fraction[][] matrix) {
        int pivotIndex = 0;
        int variableIndex = 0;

        while (variableIndex < solver.getVariableCount()) {
            for (int r = pivotIndex; r < matrix.length; r++) {
                boolean matches = !matrix[r][variableIndex].equals(Fraction.ZERO);
                if (matches) {
                    // Swap to pivot location
                    Fraction[] temp = matrix[pivotIndex];
                    matrix[pivotIndex] = matrix[r];
                    matrix[r] = temp;

                    // Scale the pivot row
                    Fraction pivotFraction = matrix[pivotIndex][variableIndex];
                    for (int c = variableIndex; c < matrix[pivotIndex].length; c++) {
                        matrix[pivotIndex][c] = matrix[pivotIndex][c].divide(pivotFraction);
                    }

                    // Subtract the pivot row from all other rows
                    for (int r2 = 0; r2 < matrix.length; r2++) {
                        if (r2 == pivotIndex) continue;

                        Fraction factor = matrix[r2][variableIndex];
                        if (factor.equals(Fraction.ZERO)) continue;

                        for (int c = variableIndex; c < matrix[r2].length; c++) {
                            matrix[r2][c] = matrix[r2][c].subtract(matrix[pivotIndex][c].multiply(factor));
                        }
                    }

                    pivotIndex += 1;
                    break;
                }
            }

            log.info("Done with variable {}", variableIndex);
            for (Fraction[] fractions : matrix) {
                log.info("{}", Arrays.stream(fractions).map(Fraction::toString).collect(Collectors.joining(", ")));
            }

            variableIndex += 1;
        }
    }

    private Fraction[][] prepareMatrix(Function<Coordinate, Integer> valueFunction) {
        Fraction[][] matrix = new Fraction[solver.getInstructionCount()][solver.getVariableCount() + 1];

        // Fill with zeros
        for (int r = 0; r < solver.getInstructionCount(); r++) {
            for (int c = 0; c < solver.getVariableCount() + 1; c++) {
                matrix[r][c] = Fraction.ZERO;
            }
        }

        List<Instruction> allInstructions = solver.allInstructions();
        for (int row = 0; row < allInstructions.size(); row++) {
            Instruction instruction = allInstructions.get(row);
            switch (instruction) {
                case ExactInstruction e: {
                    // S is at x,y
                    // c = (x,y) = valueFunction.apply(r.coordinate);
                    // S = c

                    int constant = valueFunction.apply(e.coordinate);
                    matrix[row][solver.getVariableCount()] = Fraction.of(constant);

                    int variableIndex = solver.getVariableIndex(e.subject());
                    matrix[row][variableIndex] = Fraction.ONE;

                    break;
                }
                case BetweenInstruction b: {
                    // S is between A and B
                    // 2X - A - B = 0

                    matrix[row][solver.getVariableIndex(b.subject())] = Fraction.of(2);
                    matrix[row][solver.getVariableIndex(b.other1())] = Fraction.of(-1);
                    matrix[row][solver.getVariableIndex(b.other2())] = Fraction.of(-1);

                    break;
                }
                case RelativeInstruction r: {
                    // S is x,y from A
                    // c = (x,y) = valueFunction.apply(r.coordinate);
                    // S - A = c

                    matrix[row][0] = Fraction.of(valueFunction.apply(r.relativeOffset));
                    matrix[row][solver.getVariableIndex(r.subject())] = Fraction.ONE;
                    matrix[row][solver.getVariableIndex(r.other())] = Fraction.of(-1);

                    break;
                }
            }
        }

        return matrix;
    }

    private static class Solver {
        private final Map<String, Integer> variableIndex;
        private final Map<String, List<Instruction>> instructions;
        private final Map<String, Coordinate> resolvedCoordinates;

        private Solver(Map<String, List<Instruction>> instructions, Map<String, Integer> variableIndex) {
            this.instructions = instructions;
            this.variableIndex = variableIndex;
            this.resolvedCoordinates = new HashMap<>();
        }

        public int getInstructionCount() {
            return instructions.values().stream().mapToInt(List::size).sum();
        }

        public int getVariableIndex(String variable) {
            return variableIndex.get(variable);
        }

        public int getVariableCount() {
            return variableIndex.size();
        }

        public static Solver from(String instructions) {
            Map<String, List<Instruction>> instructionMap = new HashMap<>();
            Map<String, Integer> variableIndex = new HashMap<>();

            instructions.lines()
                    .map(Day07.InstructionFactory::create)
                    .forEach(i -> {
                        instructionMap.computeIfAbsent(i.subject(), _ -> new ArrayList<>()).add(i);
                        switch (i) {
                            case RelativeInstruction r -> {
                                variableIndex.putIfAbsent(r.subject(), variableIndex.size());
                                variableIndex.putIfAbsent(r.other(), variableIndex.size());
                            }
                            case BetweenInstruction b -> {
                                variableIndex.putIfAbsent(b.subject(), variableIndex.size());
                                variableIndex.putIfAbsent(b.other1(), variableIndex.size());
                                variableIndex.putIfAbsent(b.other2(), variableIndex.size());
                            }
                            case ExactInstruction e -> {
                                variableIndex.putIfAbsent(e.subject(), variableIndex.size());
                            }
                        }
                    });

            return new Solver(instructionMap, variableIndex);
        }

        private Coordinate resolve(String subject, Set<String> tracking) throws CircularResolutionError {
            if (resolvedCoordinates.containsKey(subject)) {
                return resolvedCoordinates.get(subject);
            } else if (tracking.contains(subject)) {
                throw new CircularResolutionError("Circular dependency detected for subject: " + subject);
            }

            tracking.add(subject);

            List<Instruction> subjectInstructions = this.instructions.get(subject);
            if (subjectInstructions == null) {
                throw new IllegalArgumentException("No instruction found for subject: " + subject);
            }

            for (Instruction instruction : subjectInstructions) {
                try {
                    Coordinate result = switch (instruction) {
                        case ExactInstruction e -> {
                            resolvedCoordinates.put(subject, e.coordinate());
                            yield e.coordinate();
                        }
                        case RelativeInstruction r -> {
                            Coordinate other = resolve(r.other(), tracking);
                            Coordinate resolved = other.add(r.relativeOffset());
                            resolvedCoordinates.put(subject, resolved);
                            yield resolved;
                        }
                        case BetweenInstruction b -> {
                            Coordinate other1 = resolve(b.other1(), tracking);
                            Coordinate other2 = resolve(b.other2(), tracking);

                            int x = other1.x() + (other2.x() - other1.x()) / 2;
                            int y = other1.y() + (other2.y() - other1.y()) / 2;

                            Coordinate resolved = new Coordinate(x, y);
                            resolvedCoordinates.put(subject, resolved);

                            yield resolved;
                        }
                    };

                    tracking.remove(subject);
                    return result;
                } catch (CircularResolutionError _) {
                    // Ignore, just continue to the next instruction in the list
                    log.debug("Circular dependency detected for subject: " + subject);
                }
            }

            throw new CircularResolutionError("Not solvable: " + subjectInstructions + ", already tracking " + tracking);
        }

        public List<Instruction> allInstructions() {
            return instructions.values().stream().flatMap(List::stream).toList();
        }

        private static class CircularResolutionError extends Exception {
            public CircularResolutionError(String message) {
                super(message);
            }
        }

    }

    public sealed interface Instruction permits BetweenInstruction, ExactInstruction, RelativeInstruction {
        String subject();
    }

    public record ExactInstruction(String subject, Coordinate coordinate) implements Instruction {
    }

    public record RelativeInstruction(String subject, Coordinate relativeOffset, String other) implements Instruction {
        public Instruction inverse() {
            return new RelativeInstruction(other(), new Coordinate(-relativeOffset().x(), -relativeOffset().y()), subject());
        }
    }

    public record BetweenInstruction(String subject, String other1, String other2) implements Instruction {
    }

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

    record Fraction(BigInteger num, BigInteger denominator) {
        static final Fraction ZERO = of(0), ONE = of(1);

        static Fraction of(long n) {
            return new Fraction(BigInteger.valueOf(n), BigInteger.ONE);
        }

        Fraction {
            if (denominator.signum() == 0) throw new ArithmeticException("division by zero");
            if (denominator.signum() < 0) {
                num = num.negate();
                denominator = denominator.negate();
            }
            BigInteger g = num.gcd(denominator);
            if (!g.equals(BigInteger.ONE) && g.signum() != 0) {
                num = num.divide(g);
                denominator = denominator.divide(g);
            }
            if (num.signum() == 0) denominator = BigInteger.ONE;
        }

        Fraction add(Fraction o) {
            return new Fraction(num.multiply(o.denominator).add(o.num.multiply(denominator)), denominator.multiply(o.denominator));
        }

        Fraction subtract(Fraction o) {
            return add(o.negate());
        }

        Fraction multiply(Fraction o) {
            return new Fraction(num.multiply(o.num), denominator.multiply(o.denominator));
        }

        Fraction divide(Fraction o) {
            return new Fraction(num.multiply(o.denominator), denominator.multiply(o.num));
        }

        Fraction negate() {
            return new Fraction(num.negate(), denominator);
        }

        int signum() {
            return num.signum();
        }

        BigDecimal toBigDecimal() {
            return new BigDecimal(num).divide(new BigDecimal(denominator), RoundingMode.HALF_UP);
        }

        @Override
        public String toString() {
            return toBigDecimal().toPlainString();
//            return num + "/" + denominator;
        }
    }
}
