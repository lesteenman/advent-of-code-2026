package me.steenman.aoc2026;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.util.FileUtils;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
public class Day09 {

    private static final Set<Character> TRACES = Set.of(
            '|', '-', 'L', 'J', '7', 'F'
    );

    private enum ConnectionState {
        CONNECTED,
        DISCONNECTED,
        UNKNOWN
    }

    private enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }

    public record Outcome(long printTime, String printedTrace) {

    }

    public static final class Grid {
        private final ArrayList<Character> grid;
        private final List<Set<Character>> possibleStates;

        @Getter
        private final int height;

        @Getter
        private final int width;

        public Grid(ArrayList<Character> grid, List<Set<Character>> possibleStates, int height, int width) {
            this.grid = grid;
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

            return new Grid(
                    new ArrayList<>(chars),
                    possibleStates,
                    height,
                    width
            );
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

            return grid.get(x + y * width);
        }

        public void setCharAt(int x, int y, char c) {
            grid.set(x + y * width, c);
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

            return switch (trace) {
                case '|' -> up != ConnectionState.DISCONNECTED
                        && down != ConnectionState.DISCONNECTED
                        && left != ConnectionState.CONNECTED
                        && right != ConnectionState.CONNECTED;
                case '-' -> left != ConnectionState.DISCONNECTED
                        && right != ConnectionState.DISCONNECTED
                        && up != ConnectionState.CONNECTED
                        && down != ConnectionState.CONNECTED;
                case 'L' -> up != ConnectionState.DISCONNECTED
                        && right != ConnectionState.DISCONNECTED
                        && left != ConnectionState.CONNECTED
                        && down != ConnectionState.CONNECTED;
                case 'J' -> up != ConnectionState.DISCONNECTED
                        && left != ConnectionState.DISCONNECTED
                        && right != ConnectionState.CONNECTED
                        && down != ConnectionState.CONNECTED;
                case '7' -> down != ConnectionState.DISCONNECTED
                        && left != ConnectionState.DISCONNECTED
                        && right != ConnectionState.CONNECTED
                        && up != ConnectionState.CONNECTED;
                case 'F' -> right != ConnectionState.DISCONNECTED
                        && down != ConnectionState.DISCONNECTED
                        && left != ConnectionState.CONNECTED
                        && up != ConnectionState.CONNECTED;
                default -> false;
            };
        }

        private void populatePossibleStates() {
            // Populate the state
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    updatePossibleStates(x, y);
                }
            }
        }

        public void updatePossibleStates(int x, int y) {
            Set<Character> possibilities = new HashSet<>();

            Character c = getCharAt(x, y);
            if (c == null || c != '.') return;

            for (Character trace : TRACES) {
                if (traceCanFit(x, y, trace)) possibilities.add(trace);
            }

            setPossibleStates(x, y, possibilities);
            possibilities.clear();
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

        public void solve() {
            boolean done = false;
            while (!done) {
                done = true;

                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        Set<Character> possibleStates1 = getPossibleStates(x, y);
                        if (possibleStates1.size() == 1) {
                            done = false;

                            Character traceToPrint = possibleStates1.iterator().next();
                            setCharAt(x, y, traceToPrint);

                            updatePossibleStates(x - 1, y);
                            updatePossibleStates(x + 1, y);
                            updatePossibleStates(x, y - 1);
                            updatePossibleStates(x, y + 1);
                            setPossibleStates(x, y, Set.of());
                        }
                    }
                }
            }
        }

    }

    public Outcome solve(String input) {
        Grid grid = Grid.from(input);
        grid.populatePossibleStates();
        grid.solve();

        return new Outcome(grid.getPrintCost(), grid.toString());
    }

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
        Outcome outcome = day09.solve(input);
        log.info("Printed: {}", outcome.printedTrace);
        log.info("Cost to print: {} ms", outcome.printTime);
    }
}
