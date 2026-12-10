package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.model.Coordinate;
import me.steenman.aoc2026.util.FileUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class Day07 {

    private final Map<String, Integer> variableIndex;
    private final Fraction[][] xMatrix;
    private final Fraction[][] yMatrix;

    private Day07(Map<String, Integer> variableIndex, Fraction[][] xMatrix, Fraction[][] yMatrix) {
        this.variableIndex = variableIndex;
        this.xMatrix = xMatrix;
        this.yMatrix = yMatrix;
    }

    static void main() {
        String input = FileUtils.readInputAsString("day07");
        final Day07 day = Day07.from(input);

        log.info("The shovel is at {}", day.getCoordinates("SHOVEL"));
        log.info("The X is at {}", day.getCoordinates("X"));
    }

    public static Day07 from(String input) {
        List<Instruction> instructions = new ArrayList<>();
        Map<String, Integer> variableIndex = new HashMap<>();

        input.lines()
                .map(Day07.InstructionFactory::create)
                .forEach(i -> {
                    instructions.add(i);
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
                        case ExactInstruction e -> variableIndex.putIfAbsent(e.subject(), variableIndex.size());
                    }
                });

        Fraction[][] xMatrix = prepareMatrix(instructions, variableIndex, Coordinate::x);
        Fraction[][] yMatrix = prepareMatrix(instructions, variableIndex, Coordinate::y);

        matrixElimination(xMatrix);
        matrixElimination(yMatrix);

        return new Day07(variableIndex, xMatrix, yMatrix);
    }

    private static Fraction[][] prepareMatrix(
            List<Instruction> allInstructions,
            Map<String, Integer> variableMap,
            Function<Coordinate, Integer> valueFunction
    ) {
        int instructionCount = allInstructions.size();
        int variableCount = variableMap.size();

        Fraction[][] matrix = new Fraction[instructionCount][variableCount + 1];

        // Fill with zeros
        for (int r = 0; r < instructionCount; r++) {
            for (int c = 0; c < variableCount + 1; c++) {
                matrix[r][c] = Fraction.ZERO;
            }
        }

        for (int row = 0; row < allInstructions.size(); row++) {
            Instruction instruction = allInstructions.get(row);
            String subject = instruction.subject();
            switch (instruction) {
                case ExactInstruction e: {
                    // S is at x,y
                    // c = (x,y) = valueFunction.apply(r.coordinate);
                    // S = c

                    int constant = valueFunction.apply(e.coordinate);
                    matrix[row][variableCount] = Fraction.of(constant);

                    int variableIndex = variableMap.get(subject);
                    matrix[row][variableIndex] = Fraction.ONE;

                    break;
                }
                case BetweenInstruction b: {
                    // S is between A and B
                    // 2X - A - B = 0

                    matrix[row][variableMap.get(subject)] = Fraction.of(2);
                    matrix[row][variableMap.get(b.other1())] = Fraction.of(-1);
                    matrix[row][variableMap.get(b.other2())] = Fraction.of(-1);

                    break;
                }
                case RelativeInstruction r: {
                    // S is x,y from A
                    // c = (x,y) = valueFunction.apply(r.coordinate);
                    // S - A = c

                    matrix[row][variableCount] = Fraction.of(valueFunction.apply(r.relativeOffset));
                    matrix[row][variableMap.get(subject)] = Fraction.ONE;
                    matrix[row][variableMap.get(r.other())] = Fraction.of(-1);

                    break;
                }
            }
        }

        return matrix;
    }

    private static void matrixElimination(Fraction[][] matrix) {
        int pivotIndex = 0;
        int variableIndex = 0;

        while (variableIndex < matrix[0].length - 1) {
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

            variableIndex += 1;
        }
    }

    public Coordinate getCoordinates(String subject) {
        BigDecimal x = null, y = null;

        int variableIndex = getVariableIndex(subject);
        for (int i = 0; i < xMatrix.length; i++) {
            if (xMatrix[i][variableIndex].equals(Fraction.ONE)) {
                x = xMatrix[i][getVariableCount()].toBigDecimal();
            }

            if (yMatrix[i][variableIndex].equals(Fraction.ONE)) {
                y = yMatrix[i][getVariableCount()].toBigDecimal();
            }
        }

        if (x == null || y == null) {
            throw new IllegalStateException("Could not find x and y");
        }

        return new Coordinate(x.intValue(), y.intValue());
    }

    public int getVariableIndex(String variable) {
        return variableIndex.get(variable);
    }

    public int getVariableCount() {
        return variableIndex.size();
    }

    public sealed interface Instruction permits BetweenInstruction, ExactInstruction, RelativeInstruction {
        String subject();
    }

    public record ExactInstruction(String subject, Coordinate coordinate) implements Instruction {
    }

    public record RelativeInstruction(String subject, Coordinate relativeOffset, String other) implements Instruction {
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

        BigDecimal toBigDecimal() {
            return new BigDecimal(num).divide(new BigDecimal(denominator), RoundingMode.HALF_UP);
        }

        @Override
        public String toString() {
            return toBigDecimal().toPlainString();
        }
    }
}
