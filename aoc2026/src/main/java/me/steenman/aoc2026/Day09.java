package me.steenman.aoc2026;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.util.FileUtils;
import org.jspecify.annotations.Nullable;

import java.util.*;

@Slf4j
public class Day09 {

    private static final Set<Character> TRACES = Set.of(
            '|', '-', 'L', 'J', '7', 'F'
    );

    private static final Map<Character, Set<Direction>> TRACE_EXITS = Map.of(
            '|', EnumSet.of(Direction.UP, Direction.DOWN),
            '-', EnumSet.of(Direction.LEFT, Direction.RIGHT),
            'L', EnumSet.of(Direction.UP, Direction.RIGHT),
            'J', EnumSet.of(Direction.UP, Direction.LEFT),
            '7', EnumSet.of(Direction.DOWN, Direction.LEFT),
            'F', EnumSet.of(Direction.DOWN, Direction.RIGHT)
    );

    private enum ConnectionState {
        CONNECTED,
        DISCONNECTED,
        UNKNOWN
    }

    public enum GridState {
        UNSOLVED,
        INVALID,
        SOLVED
    }

    private enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

        final int dx, dy;

        Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }

        Direction opposite() {
            return switch (this) {
                case UP -> DOWN; case DOWN -> UP; case LEFT -> RIGHT; case RIGHT -> LEFT;
            };
        }

        Coordinate next(Coordinate coordinate) {
            return new Coordinate(coordinate.x() + dx, coordinate.y() + dy);
        }
    }

    public record Outcome(long printTime, String printedTrace) {

    }

    public static final class Grid {
        private final List<Character> gridTraces;
        private final List<Set<Character>> possibleStates;

        @Getter
        private final int height;

        @Getter
        private final int width;

        @Getter
        private long unsolvedCount;

        public Grid(List<Character> gridTraces, List<Set<Character>> possibleStates, int height, int width) {
            this.gridTraces = gridTraces;
            this.possibleStates = possibleStates;
            this.height = height;
            this.width = width;
        }

        public static Grid from(String input) {
            int width = input.trim().indexOf("\n");
            String trimmed = input.replaceAll("\\s", "");
            int height = trimmed.length() / width;

            ArrayList<Set<Character>> possibleStates = new ArrayList<>(height * width);
            for (int i = 0; i < height * width; i++) {
                possibleStates.add(new HashSet<>());
            }

            // Create a list from the characters in trimmed
            List<Character> chars = trimmed.chars().mapToObj(c -> (char) c).toList();

            Grid grid = new Grid(
                    new ArrayList<>(chars),
                    possibleStates,
                    height,
                    width
            );
            grid.populatePossibleStates();
            grid.unsolvedCount = grid.gridTraces.stream().filter(c -> c == '.').count();
            return grid;
        }

        private void collapsePosition(int x, int y, Character traceToPrint) throws IllegalGridStateException {
            setCharAt(x, y, traceToPrint);
            updatePossibleStates(x - 1, y);
            updatePossibleStates(x + 1, y);
            updatePossibleStates(x, y - 1);
            updatePossibleStates(x, y + 1);
            setPossibleStates(x, y, Set.of());
            unsolvedCount -= 1;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    sb.append(getCharAt(x, y));
                }
                sb.append("\n");
            }
            return sb.toString();
        }

        public @Nullable Character getCharAt(int x, int y) {
            if (x < 0 || x >= width || y < 0 || y >= height) return null;

            return gridTraces.get(x + y * width);
        }

        public void setCharAt(int x, int y, char c) {
            gridTraces.set(x + y * width, c);
        }

        public void setPossibleStates(int x, int y, Set<Character> possibleStates) {
            Set<Character> set = this.possibleStates.get(x + y * width);
            set.clear();
            set.addAll(possibleStates);
        }

        public Set<Character> getPossibleStates(int x, int y) {
            return this.possibleStates.get(x + y * width);
        }

        public boolean traceCanFit(int x, int y, char trace) {
            ConnectionState up = determineConnectionState(this, x, y, Direction.UP);
            ConnectionState down = determineConnectionState(this, x, y, Direction.DOWN);
            ConnectionState left = determineConnectionState(this, x, y, Direction.LEFT);
            ConnectionState right = determineConnectionState(this, x, y, Direction.RIGHT);

            Set<Direction> exits = TRACE_EXITS.get(trace);
            for (Direction direction : Direction.values()) {
                ConnectionState state = determineConnectionState(this, x, y, direction);
                if (exits.contains(direction) && state == ConnectionState.DISCONNECTED) {
                    return false;
                }

                if (!exits.contains(direction) && state == ConnectionState.CONNECTED) {
                    return false;
                }
            }

            return true;

//            return switch (trace) {
//                case '|' -> up != ConnectionState.DISCONNECTED
//                        && down != ConnectionState.DISCONNECTED
//                        && left != ConnectionState.CONNECTED
//                        && right != ConnectionState.CONNECTED;
//                case '-' -> left != ConnectionState.DISCONNECTED
//                        && right != ConnectionState.DISCONNECTED
//                        && up != ConnectionState.CONNECTED
//                        && down != ConnectionState.CONNECTED;
//                case 'L' -> up != ConnectionState.DISCONNECTED
//                        && right != ConnectionState.DISCONNECTED
//                        && left != ConnectionState.CONNECTED
//                        && down != ConnectionState.CONNECTED;
//                case 'J' -> up != ConnectionState.DISCONNECTED
//                        && left != ConnectionState.DISCONNECTED
//                        && right != ConnectionState.CONNECTED
//                        && down != ConnectionState.CONNECTED;
//                case '7' -> down != ConnectionState.DISCONNECTED
//                        && left != ConnectionState.DISCONNECTED
//                        && right != ConnectionState.CONNECTED
//                        && up != ConnectionState.CONNECTED;
//                case 'F' -> right != ConnectionState.DISCONNECTED
//                        && down != ConnectionState.DISCONNECTED
//                        && left != ConnectionState.CONNECTED
//                        && up != ConnectionState.CONNECTED;
//                default -> false;
//            };
        }

        private void populatePossibleStates() {
            // Populate the state
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    try {
                        updatePossibleStates(x, y);
                    } catch (IllegalGridStateException e) {
                        throw new IllegalStateException("Should never happen at this point, invalid input?", e);
                    }
                }
            }
        }

        private void updatePossibleStates(int x, int y) throws IllegalGridStateException {
            Set<Character> possibilities = new HashSet<>();

            Character c = getCharAt(x, y);
            if (c == null || c != '.') return;

            for (Character trace : TRACES) {
                if (traceCanFit(x, y, trace)) possibilities.add(trace);
            }

            setPossibleStates(x, y, possibilities);

            if (possibilities.isEmpty()) {
                throw new IllegalGridStateException("Collapsing resulted in an invalid state at " + x + "," + y);
            }
        }

        private long getPrintCost() {
            long totalCost = 0;
            for (int x = 0; x < this.width; x++) {
                for (int y = 0; y < this.height; y++) {
                    Character trace = getCharAt(x, y);
                    long base = switch (trace) {
                        case '|' -> 2;
                        case '-' -> 3;
                        case 'F' -> 5;
                        case '7' -> 7;
                        case 'L' -> 11;
                        case 'J' -> 13;
                        case null -> 0;
                        default -> 0;
                    };
                    if (base == 0) continue;

                    long multiplier = 1 + y + x * 1000L;

                    totalCost += base * multiplier;
                }
            }

            return totalCost;
        }

        public Day09.GridState getState() {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    Set<Character> possibleStates = getPossibleStates(x, y);
                    if (!possibleStates.isEmpty()) continue;

                    Character charAt = getCharAt(x, y);
                    if (charAt != null && charAt == '.') {
                        return GridState.INVALID;
                    }
                }
            }

            Set<Integer> leftToVisit = new HashSet<>();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    Character charAt = getCharAt(x, y);
                    if (charAt != null && charAt != '#') {
                        leftToVisit.add(x + y * width);
                    }
                }
            }

            boolean canTravel = true;
            int optionX, optionY, x = 0, y = 0;
            while (canTravel) {
                leftToVisit.remove(x + y * width);

                Character charAt = getCharAt(x, y);
                if (charAt == null) {
                    log.error("Traveled off the board");
                    return GridState.INVALID;
                }
                if (charAt == '.') return GridState.UNSOLVED;

                switch (charAt) {
                    case '7':
                        optionX = x - 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x;
                        optionY = y + 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    case 'L':
                        optionX = x + 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x;
                        optionY = y - 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    case 'F':
                        optionX = x + 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x;
                        optionY = y + 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    case 'J':
                        optionX = x - 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x;
                        optionY = y - 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    case '-':
                        optionX = x - 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x + 1;
                        optionY = y;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    case '|':
                        optionX = x;
                        optionY = y - 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        optionX = x;
                        optionY = y + 1;
                        if (leftToVisit.contains(optionX + optionY * width)) {
                            x = optionX;
                            y = optionY;
                            continue;
                        }

                        canTravel = false;
                        break;
                    default:
                        log.debug("Ended up on a dead end at {}, {}, char={}", x, y, charAt);
                        return GridState.UNSOLVED;
                }
            }

            return leftToVisit.isEmpty() ? GridState.SOLVED : GridState.INVALID;
        }

        public Day09.GridState getState(Coordinate start) {
            Character charAt = getCharAt(start.x(), start.y());
            Set<Direction> directions = TRACE_EXITS.get(charAt);
            Direction lastDirection = directions.iterator().next();
            Coordinate current = lastDirection.next(start);

            while (!current.equals(start)) {
                charAt = getCharAt(current.x(), current.y());
                if (charAt == null || charAt == '#') return GridState.INVALID;
                if (charAt == '.') return GridState.UNSOLVED;

                Direction opposite = lastDirection.opposite();
                Set<Direction> validDirections = TRACE_EXITS.get(charAt);
                lastDirection = validDirections.stream().filter(d -> opposite != d).iterator().next();
                current = lastDirection.next(current);
            }

//            log.debug("Found the start again. Solved if all tiles are placed, loop otherwise");
            return unsolvedCount == 0 ? GridState.SOLVED : GridState.INVALID;
        }

        public boolean isConnected(Coordinate from, Coordinate to) {
            Character charAt = getCharAt(from.x(), from.y());
            if (charAt == null) return false;

            int xDiff = to.x() - from.x();
            int yDiff = to.y() - from.y();

            return switch (charAt) {
                case '.', '#' -> false;
                case 'L' -> (yDiff == 0 && xDiff == 1)
                        || (yDiff == -1 && xDiff == 0);
                case 'F' -> (yDiff == 0 && xDiff == 1)
                        || (yDiff == 1 && xDiff == 0);
                case 'J' -> (xDiff == -1 && yDiff == 0)
                        || (xDiff == 0 && yDiff == -1);
                case '7' -> (xDiff == -1 && yDiff == 0)
                        || (yDiff == 1 && xDiff == 0);
                case '-' -> (xDiff == -1 && yDiff == 0)
                        || (xDiff == 1 && yDiff == 0);
                case '|' -> (xDiff == 0 && yDiff == 1)
                        || (xDiff == 0 && yDiff == -1);
                default -> throw new IllegalStateException("Invalid character: " + charAt);
            };
        }

        public Grid copy() {
            List<Character> charactersCopy = new ArrayList<>(gridTraces);
            List<Set<Character>> possibleStatesCopy = new ArrayList<>();
            for (Set<Character> possibleState : possibleStates) {
                possibleStatesCopy.add(new HashSet<>(possibleState));
            }
            Grid gridCopy = new Grid(charactersCopy, possibleStatesCopy, height, width);
            gridCopy.unsolvedCount = this.unsolvedCount;
            return gridCopy;
        }
    }

    public Outcome solvePartial(String input) {
        Grid grid = getPartiallySolvedGrid(input);

        return new Outcome(grid.getPrintCost(), grid.toString());
    }

    public Outcome solveFull(String input) {
        Grid grid = getPartiallySolvedGrid(input);

        Grid solved = fullySolve(grid);

        return new Outcome(solved.getPrintCost(), solved.toString());
    }

    private static Grid getPartiallySolvedGrid(String input) {
        Grid grid = Grid.from(input);
        grid.populatePossibleStates();

        boolean done = false;
        while (!done) {
            done = true;

            for (int y = 0; y < grid.height; y++) {
                for (int x = 0; x < grid.width; x++) {
                    Set<Character> possibleStates1 = grid.getPossibleStates(x, y);
                    if (possibleStates1.size() == 1) {
                        done = false;

                        Character traceToPrint = possibleStates1.iterator().next();
                        try {
                            grid.collapsePosition(x, y, traceToPrint);
                        } catch (IllegalGridStateException e) {
                            throw new IllegalStateException("Should never happen at this point, invalid input?", e);
                        }
                    }
                }
            }
        }

        return grid;
    }

    private static Grid fullySolve(Grid inputGrid) {
        // Can't be done with a straight up wave collapse; We need to do some kind of search over possible states.
        // Keep track of possible options if we have no sets with a single option, and see if they resolve to a solved
        // state.

        List<Coordinate> lowestCoordinates = new ArrayList<>();
        Stack<BranchCandidate> candidates = new Stack<>();
        candidates.add(new BranchCandidate(inputGrid, null));
        int iteration = 0;
        while (!candidates.isEmpty()) {
            BranchCandidate currentCandidate = candidates.pop();
            Grid grid = currentCandidate.grid();

            iteration += 1;
            if (iteration % 500 == 0) {
                log.info("Iteration {} with {} candidates remaining, {} left to be solved", iteration, candidates.size(), grid.getUnsolvedCount());
            }

            boolean done = false;
            try {
                while (!done) {
                    done = true;

                    for (int y = 0; y < grid.height; y++) {
                        for (int x = 0; x < grid.width; x++) {
                            Character charAt = grid.getCharAt(x, y);
                            if (charAt == null || charAt != '.') {
                                continue;
                            }

                            Set<Character> possibleStates = grid.getPossibleStates(x, y);
                            if (possibleStates.isEmpty()) {
                                throw new IllegalGridStateException("No possible states at " + x + ", " + y);
                            }

                            if (possibleStates.size() == 1) {
                                done = false;

                                Character traceToPrint = possibleStates.iterator().next();
                                grid.collapsePosition(x, y, traceToPrint);
                                GridState state = grid.getState(new Coordinate(x, y));
                                if (state == GridState.SOLVED) {
                                    return grid;
                                } else if (state == GridState.INVALID) {
                                    throw new IllegalGridStateException("Loop detected");
                                }
                            }
                        }
                    }
                }
            } catch (IllegalGridStateException e) {
                log.debug("Hit a dead end, next candidate ({} candidates remain): {}", candidates.size(), e.getMessage());
                continue;
            }

            GridState state = grid.getState();

            if (state == GridState.SOLVED) {
                return grid;
            }

            if (state == GridState.INVALID) {
                // Not a valid candidate to continue with
                continue;
            }

            // Otherwise, we're generating new candidates.
            int lowestState = -1;
            lowestCoordinates.clear();
            for (int y = 0; y < grid.height; y++) {
                for (int x = 0; x < grid.width; x++) {
                    Character charAt = grid.getCharAt(x, y);
                    if (charAt == null || charAt != '.') continue;

                    Set<Character> possibleStates = grid.getPossibleStates(x, y);
                    if (possibleStates.isEmpty()) {
                        throw new IllegalStateException("No possible states for coordinate " + x + ", " + y);
                    }

                    if (lowestState == -1 || possibleStates.size() < lowestState) {
                        lowestCoordinates.clear();
                        lowestState = possibleStates.size();
                    } else if (possibleStates.size() > lowestState) {
                        continue;
                    }

                    lowestCoordinates.add(new Coordinate(x, y));
                }
            }

            Coordinate branchCoordinate = currentCandidate.branchCoordinate();
            Coordinate nextToCollapse = branchCoordinate == null ? lowestCoordinates.getFirst() : Collections.min(lowestCoordinates, Comparator
                    .comparing((Coordinate c) -> grid.isConnected(branchCoordinate, c))
                    .thenComparing((Coordinate c) -> Math.abs(c.x() - branchCoordinate.x()) + Math.abs(c.y() - branchCoordinate.y())));
            Set<Character> possibleStates = grid.getPossibleStates(nextToCollapse.x(), nextToCollapse.y());
            for (Character possibleState : possibleStates) {
                Grid copy = grid.copy();
                try {
                    copy.collapsePosition(nextToCollapse.x(), nextToCollapse.y(), possibleState);
                    GridState stateOfBranch = copy.getState(nextToCollapse);
                    if (stateOfBranch == GridState.SOLVED) {
                        return copy;
                    }
                    if (stateOfBranch == GridState.UNSOLVED) {
                        candidates.add(new BranchCandidate(copy, nextToCollapse));
                    }
                } catch (IllegalGridStateException e) {
                    log.error("Tried to collapse to a non-valid candidate, mistake?", e);
                }
            }
        }

        throw new IllegalStateException("Could not fully solve grid");
    }

    private record BranchCandidate(Grid grid, @Nullable Coordinate branchCoordinate) {}

    private static ConnectionState determineConnectionState(Grid grid, int x, int y, Direction direction) {
        Character c;
        return switch (direction) {
            case UP:
                c = grid.getCharAt(x, y - 1);
                yield switch (c) {
                    case '.' -> ConnectionState.UNKNOWN;
                    case '#', 'L', 'J', '-' -> ConnectionState.DISCONNECTED;
                    case 'F', '7', '|' -> ConnectionState.CONNECTED;
                    case null -> ConnectionState.DISCONNECTED;
                    default -> throw new IllegalStateException("Invalid character: " + c);
                };
            case RIGHT:
                c = grid.getCharAt(x + 1, y);
                yield switch (c) {
                    case '.' -> ConnectionState.UNKNOWN;
                    case '#', 'L', 'F', '|' -> ConnectionState.DISCONNECTED;
                    case '7', 'J', '-' -> ConnectionState.CONNECTED;
                    case null -> ConnectionState.DISCONNECTED;
                    default -> throw new IllegalStateException("Invalid character: " + c);
                };
            case DOWN:
                c = grid.getCharAt(x, y + 1);
                yield switch (c) {
                    case '.' -> ConnectionState.UNKNOWN;
                    case '#', 'F', '7', '-' -> ConnectionState.DISCONNECTED;
                    case 'L', 'J', '|' -> ConnectionState.CONNECTED;
                    case null -> ConnectionState.DISCONNECTED;
                    default -> throw new IllegalStateException("Invalid character: " + c);
                };
            case LEFT:
                c = grid.getCharAt(x - 1, y);
                yield switch (c) {
                    case '.' -> ConnectionState.UNKNOWN;
                    case '#', '7', 'J', '|' -> ConnectionState.DISCONNECTED;
                    case 'F', 'L', '-' -> ConnectionState.CONNECTED;
                    case null -> ConnectionState.DISCONNECTED;
                    default -> throw new IllegalStateException("Invalid character: " + c);
                };
        };
    }

    static void main() {
        final String input = FileUtils.readInputAsString("day09");
        log.info("Input: {}", input);
        Day09 day09 = new Day09();
        Outcome outcome = day09.solvePartial(input);

        log.info("Printed: {}", outcome.printedTrace);
        log.info("Time to print: {} ms", outcome.printTime);

        Outcome fullySolvedOutcome = day09.solveFull(input);
        log.info("Fully solved: {}", fullySolvedOutcome.printedTrace);
        log.info("Time to print: {}", fullySolvedOutcome.printTime);
    }

    public static class IllegalGridStateException extends Exception {
        public IllegalGridStateException(String message) {
            super(message);
        }
    }
}
