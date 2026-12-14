package me.steenman.aoc2026;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.algo.dijkstra.Candidate;
import me.steenman.aoc2026.algo.dijkstra.Dijkstra;
import me.steenman.aoc2026.model.Coordinate;
import me.steenman.aoc2026.model.Direction;
import me.steenman.aoc2026.model.Side;
import me.steenman.aoc2026.util.FileUtils;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@AllArgsConstructor
public class Day12 {
    private final Map<RoomAtLevel, Map<TraversalDirection, Long>> distanceCache;
    private final Map<Character, Room> roomDefinitions;

    private static final char WALL = '#';
    private static final char PATH = '.';

    static void main() {
        String input = FileUtils.readInputAsString("day12");

        Day12 day12 = Day12.fromInput(input);
        long steps = day12.getFewestStepsToTraverse(9, 'T');
        log.info("Steps to workshop: {}", steps);
    }

    public static Day12 fromInput(String testInput) {
        Map<Character, Room> roomDefinitions = new HashMap<>();

        StringBuilder recursiveMapBuilder = new StringBuilder();
        StringBuilder roomMapBuilder = new StringBuilder();
        final Pattern roomIdPattern = Pattern.compile("Room \"([a-zA-Z0-9])\":");

        char roomId = 0;
        int roomSize = 0;
        boolean buildingRecursiveMap = false;
        boolean buildingRoomMap = false;

        List<String> inputLines = testInput.lines().toList();
        for (String inputLine : inputLines) {
            Matcher roomIdMatcher = roomIdPattern.matcher(inputLine);
            if (roomIdMatcher.matches()) {
                if (roomId != 0) {
                    Room room = new Room(roomId, roomSize, recursiveMapBuilder.toString(), roomMapBuilder.toString());
                    roomDefinitions.put(roomId, room);

                    recursiveMapBuilder = new StringBuilder();
                    roomMapBuilder = new StringBuilder();
                }

                roomId = roomIdMatcher.group(1).charAt(0);
                buildingRecursiveMap = false;
                buildingRoomMap = false;
                continue;
            }

            if (inputLine.isEmpty()) {
                if (!buildingRecursiveMap && !buildingRoomMap) buildingRecursiveMap = true;
                else if (buildingRecursiveMap) {
                    buildingRoomMap = true;
                    buildingRecursiveMap = false;
                }
                continue;
            }

            if (buildingRecursiveMap) {
                if (roomSize != 0 && roomSize != inputLine.length()) throw new IllegalStateException("Room size mismatch");
                roomSize = inputLine.length();
                recursiveMapBuilder.append(inputLine);
            }
            else if (buildingRoomMap) roomMapBuilder.append(inputLine);
            else throw new RuntimeException("Invalid input line: " + inputLine);
        }

        Room room = new Room(roomId, roomSize, recursiveMapBuilder.toString(), roomMapBuilder.toString());
        roomDefinitions.put(roomId, room);

        HashMap<RoomAtLevel, Map<TraversalDirection, Long>> traversalDistanceCache = new HashMap<>();
        for (Room r : roomDefinitions.values()) {
            Map<TraversalDirection, Long> traversalCosts = getRoomTraversalCosts(r);
            traversalDistanceCache.put(new RoomAtLevel(r.id, 0, r), traversalCosts);
        }

        return new Day12(traversalDistanceCache, roomDefinitions);
    }

    public long getFewestStepsToTraverse(int recursiveExpansions, char startingRoom) {
        RoomAtLevel initialRoomAtLevel = new RoomAtLevel(startingRoom, recursiveExpansions, roomDefinitions.get(startingRoom));
        Map<TraversalDirection, Long> traversalCosts = getBlueprintTraversalCost(initialRoomAtLevel);

        // Subtract 1, since we start on the leftmost column - we don't "step in" to the workshop.
        return traversalCosts.get(TraversalDirection.EAST_WEST) - 1;
    }

    private Map<TraversalDirection, Long> getBlueprintTraversalCost(RoomAtLevel roomAtLevel) {
        if (distanceCache.containsKey(roomAtLevel)) return distanceCache.get(roomAtLevel);
        Map<TraversalDirection, Long> blueprintTraversalCosts = new HashMap<>();

        int roomSize = roomAtLevel.room.size;

        for (Side originSide : Side.values()) {
            List<Candidate<Coordinate>> startingNodes = List.of(new Candidate<>(0, blueprintEntranceOnSide(roomAtLevel.room, originSide)));
            for (Side targetSide : Side.values()) {
                if (originSide == targetSide) continue;
                Map<Coordinate, Long> costMap = Dijkstra.determineCosts(startingNodes, (Candidate<Coordinate> c) -> {
                    Coordinate coordinate = c.node();
                    List<Candidate<Coordinate>> nextCandidates = new ArrayList<>();

                    boolean isAtVerticalEdge = coordinate.x() % 2 == 0 && coordinate.y() % 2 == 1;
                    if (isAtVerticalEdge) {
                        if (coordinate.x() > 0) {
                            // Generate candidates if we travel to the left
                            RoomAtLevel candidateRoom = getRoomAtLevel(roomAtLevel, new Coordinate(coordinate.x() - 1, coordinate.y()));
                            Map<TraversalDirection, Long> traversalCosts = getBlueprintTraversalCost(candidateRoom);
                            for (TraversalDirection traversalDirection : TraversalDirection.allFrom(Side.RIGHT)) {
                                Long cost = traversalCosts.get(traversalDirection.cacheKey());
                                if (cost == null) continue;
                                nextCandidates.add(new Candidate<>(c.cost() + cost, traversalDirection.next(coordinate)));
                            }
                        }

                        if (coordinate.x() < roomSize * 2) {
                            // Generate candidates if we travel to our right
                            RoomAtLevel candidateRoom = getRoomAtLevel(roomAtLevel, new Coordinate(coordinate.x() + 1, coordinate.y()));
                            Map<TraversalDirection, Long> traversalCosts = getBlueprintTraversalCost(candidateRoom);
                            for (TraversalDirection traversalDirection : TraversalDirection.allFrom(Side.LEFT)) {
                                Long cost = traversalCosts.get(traversalDirection.cacheKey());
                                if (cost == null) continue;
                                nextCandidates.add(new Candidate<>(c.cost() + cost, traversalDirection.next(coordinate)));
                            }
                        }

                    } else {
                        // Generate candidates if we travel up
                        if (coordinate.y() > 0) {
                            RoomAtLevel candidateRoom = getRoomAtLevel(roomAtLevel, new Coordinate(coordinate.x(), coordinate.y() - 1));
                            Map<TraversalDirection, Long> traversalCosts = getBlueprintTraversalCost(candidateRoom);
                            for (TraversalDirection traversalDirection : TraversalDirection.allFrom(Side.DOWN)) {
                                Long cost = traversalCosts.get(traversalDirection.cacheKey());
                                if (cost == null) continue;
                                nextCandidates.add(new Candidate<>(c.cost() + cost, traversalDirection.next(coordinate)));
                            }
                        }

                        // Generate candidates if we travel down
                        if (coordinate.y() < roomSize * 2) {
                            RoomAtLevel candidateRoom = getRoomAtLevel(roomAtLevel, new Coordinate(coordinate.x(), coordinate.y() + 1));
                            Map<TraversalDirection, Long> traversalCosts = getBlueprintTraversalCost(candidateRoom);
                            for (TraversalDirection traversalDirection : TraversalDirection.allFrom(Side.UP)) {
                                Long cost = traversalCosts.get(traversalDirection.cacheKey());
                                if (cost == null) continue;
                                nextCandidates.add(new Candidate<>(c.cost() + cost, traversalDirection.next(coordinate)));
                            }
                        }
                    }

                    return nextCandidates;
                });

                TraversalDirection key = TraversalDirection.from(originSide, targetSide).cacheKey();
                Long cost = costMap.get(blueprintEntranceOnSide(roomAtLevel.room, targetSide));
                if (blueprintTraversalCosts.containsKey(key) && !Objects.equals(blueprintTraversalCosts.get(key), cost)) throw new IllegalStateException("Cost for " + key + " is " + blueprintTraversalCosts.get(key) + " but should be " + cost);
                blueprintTraversalCosts.put(key, cost);
            }
        }

        distanceCache.put(roomAtLevel, blueprintTraversalCosts);
        return blueprintTraversalCosts;
    }

    private RoomAtLevel getRoomAtLevel(RoomAtLevel roomAtLevel, Coordinate coordinate) {
        char tileAtEastSide = roomAtLevel.room.charAtBlueprint(coordinate);
        Room room = roomDefinitions.get(tileAtEastSide);
        if (room == null) throw new IllegalStateException("Room at " + coordinate + " is null");
        return new RoomAtLevel(tileAtEastSide, roomAtLevel.expansionsToGo - 1, room);
    }

    private static Coordinate roomEntranceOnSide(Room room, Side side) {
        int roomMiddle = room.size / 2;
        return switch(side) {
            case UP -> new Coordinate(roomMiddle, 0);
            case DOWN -> new Coordinate(roomMiddle, room.size - 1);
            case LEFT -> new Coordinate(0, roomMiddle);
            case RIGHT -> new Coordinate(room.size - 1, roomMiddle);
        };
    }

    private static Coordinate blueprintEntranceOnSide(Room room, Side side) {
        int roomMiddle = room.size;
        return switch(side) {
            case UP -> new Coordinate(roomMiddle, 0);
            case DOWN -> new Coordinate(roomMiddle, room.size * 2);
            case LEFT -> new Coordinate(0, roomMiddle);
            case RIGHT -> new Coordinate(room.size * 2, roomMiddle);
        };
    }

    private static Map<TraversalDirection, Long> getRoomTraversalCosts(Room room) {
        final Map<TraversalDirection, Long> traversalMap = new HashMap<>();

        for (Side side : Side.values()) {
            List<Candidate<Coordinate>> startingNodes = List.of(new Candidate<>(1, roomEntranceOnSide(room, side)));
            for (Side targetSide : Side.values()) {
                if (side == targetSide) continue;
                Map<Coordinate, Long> costMap = Dijkstra.determineCosts(startingNodes, (Candidate<Coordinate> c) -> {
                    List<Candidate<Coordinate>> nextCandidates = new ArrayList<>();
                    for (Direction d : Direction.values()) {
                        Coordinate next = d.next(c.node());
                        if (room.isWall(next)) continue;
                        nextCandidates.add(new Candidate<>(c.cost() + 1, next));
                    }
                    return nextCandidates;
                });
                TraversalDirection key = TraversalDirection.from(side, targetSide).cacheKey();
                Long cost = costMap.get(roomEntranceOnSide(room, targetSide));
                if (traversalMap.containsKey(key) && !Objects.equals(traversalMap.get(key), cost)) throw new IllegalStateException("Cost for " + key + " is " + traversalMap.get(key) + " but should be " + cost);
                traversalMap.put(key, cost);
            }
        }

        return traversalMap;
    }

    private static void printDistanceMap(Room room, Map<Coordinate, Long> distanceMap) {
        for (int l = 0; l < room.size; l++) {
            StringBuilder line = new StringBuilder();
            for (int k = 0; k < room.size; k++) {
                Coordinate coordinate = new Coordinate(k, l);
                if (room.isWall(coordinate)) {
                    line.append("#");
                    continue;
                }
                if (distanceMap.containsKey(coordinate)) {
                    line.append(distanceMap.get(coordinate));
                } else {
                    line.append(" ");
                }
            }
            log.info(line.toString());
        }
    }

    private static void printRoomMap(Room room) {
        for (int l = 0; l < room.size; l++) {
            StringBuilder line = new StringBuilder();
            for (int k = 0; k < room.size; k++) {
                Coordinate coordinate = new Coordinate(k, l);
                if (room.isWall(coordinate)) {
                    line.append(WALL);
                } else {
                    line.append(PATH);
                }
            }
            log.info(line.toString());
        }
    }

    private static void printRecursiveMap(Room room) {
        for (int l = 0; l < room.size; l++) {
            StringBuilder line = new StringBuilder();
            for (int k = 0; k < room.size; k++) {
                Coordinate coordinate = new Coordinate(k, l);
                Integer idx = room.coordinateToLong(coordinate.x(), coordinate.y());
                char c = room.blueprint.charAt(idx);
                line.append(c);
            }
            log.info(line.toString());
        }
    }

    private record Room(char id, int size, String blueprint, String roomMap) {
        public Integer coordinateToLong(int x, int y) {
            return (y * size) + x;
        }

        public boolean isWall(Coordinate coordinate) {
            return charAtRoomMap(coordinate) == WALL;
        }

        public char charAtBlueprint(Coordinate coordinate) {
            // Blueprint is traversed through double coordinates
            if (coordinate.x() < 0 || coordinate.x() >= size * 2) return WALL;
            if (coordinate.y() < 0 || coordinate.y() >= size * 2) return WALL;
            int i = coordinateToLong((coordinate.x() - 1) / 2, (coordinate.y() - 1) / 2);
            return blueprint.charAt(i);
        }

        public char charAtRoomMap(Coordinate coordinate) {
            if (coordinate.x() < 0 || coordinate.x() >= size) return WALL;
            if (coordinate.y() < 0 || coordinate.y() >= size) return WALL;
            int i = coordinateToLong(coordinate.x(), coordinate.y());
            return roomMap.charAt(i);
        }

    }

    private record RoomAtLevel(
            char id,
            int expansionsToGo,
            Room room) {
        @Override
        public boolean equals(@Nullable Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            RoomAtLevel roomAtLevel = (RoomAtLevel) o;
            return id == roomAtLevel.id && expansionsToGo == roomAtLevel.expansionsToGo;
        }

        @Override
        public int hashCode() {
            int result = id;
            result = 31 * result + expansionsToGo;
            return result;
        }
    }

    private enum TraversalDirection {
        NORTH_SOUTH(null),
        SOUTH_NORTH(NORTH_SOUTH),
        EAST_WEST(null),
        WEST_EAST(EAST_WEST),
        NORTH_EAST(null),
        EAST_NORTH(NORTH_EAST),
        SOUTH_EAST(null),
        EAST_SOUTH(SOUTH_EAST),
        NORTH_WEST(null),
        WEST_NORTH(NORTH_WEST),
        SOUTH_WEST(null),
        WEST_SOUTH(SOUTH_WEST);

        @Nullable
        private final TraversalDirection cacheKey;

        TraversalDirection(@Nullable TraversalDirection cacheKey) {
            this.cacheKey = cacheKey;
        }

        public static TraversalDirection from(Direction startingDirection, Direction direction) {
            return switch(startingDirection) {
                case UP -> switch(direction) {
                    case UP -> throw new IllegalStateException("Can't traverse to itself");
                    case DOWN -> NORTH_SOUTH;
                    case LEFT -> NORTH_WEST;
                    case RIGHT -> NORTH_EAST;
                };
                case DOWN -> switch(direction) {
                    case UP -> SOUTH_NORTH;
                    case DOWN -> throw new IllegalStateException("Can't traverse to itself");
                    case LEFT -> SOUTH_WEST;
                    case RIGHT -> SOUTH_EAST;
                };
                case LEFT -> switch(direction) {
                    case UP -> WEST_NORTH;
                    case DOWN -> WEST_SOUTH;
                    case LEFT -> throw new IllegalStateException("Can't traverse to itself");
                    case RIGHT -> WEST_EAST;
                };
                case RIGHT -> switch(direction) {
                    case UP -> EAST_NORTH;
                    case DOWN -> EAST_SOUTH;
                    case LEFT -> EAST_WEST;
                    case RIGHT -> throw new IllegalStateException("Can't traverse to itself");
                };
            };
        }

        public static TraversalDirection from(Side startingSide, Side targetSide) {
            return switch(startingSide) {
                case Side.UP -> switch(targetSide) {
                    case UP -> throw new IllegalStateException("Can't traverse to itself");
                    case DOWN -> NORTH_SOUTH;
                    case LEFT -> NORTH_WEST;
                    case RIGHT -> NORTH_EAST;
                };
                case Side.DOWN -> switch(targetSide) {
                    case UP -> SOUTH_NORTH;
                    case DOWN -> throw new IllegalStateException("Can't traverse to itself");
                    case LEFT -> SOUTH_WEST;
                    case RIGHT -> SOUTH_EAST;
                };
                case Side.LEFT -> switch(targetSide) {
                    case UP -> WEST_NORTH;
                    case DOWN -> WEST_SOUTH;
                    case LEFT -> throw new IllegalStateException("Can't traverse to itself");
                    case RIGHT -> WEST_EAST;
                };
                case Side.RIGHT -> switch(targetSide) {
                    case UP -> EAST_NORTH;
                    case DOWN -> EAST_SOUTH;
                    case LEFT -> EAST_WEST;
                    case RIGHT -> throw new IllegalStateException("Can't traverse to itself");
                };
            };
        }

        public static TraversalDirection[] validDirectionsFrom(Coordinate coordinate) {
            boolean isAtVerticalEdge = coordinate.x() % 2 == 0 && coordinate.y() % 2 == 1;
            boolean isAtHorizontalEdge = coordinate.y() % 2 == 0 && coordinate.x() % 2 == 1;
            if (!(isAtVerticalEdge || isAtHorizontalEdge)) throw new IllegalArgumentException("Invalid coordinate - not any edge: " + coordinate);

            return isAtVerticalEdge ?
                    new TraversalDirection[]{EAST_WEST, EAST_NORTH, EAST_SOUTH, WEST_EAST, WEST_NORTH, WEST_SOUTH}
                    : new TraversalDirection[]{NORTH_EAST, NORTH_WEST, NORTH_SOUTH, SOUTH_EAST, SOUTH_WEST, SOUTH_NORTH};
        }

        public static TraversalDirection[] validDirectionsFrom(Coordinate coordinate, Direction direction) {
            boolean isAtVerticalEdge = coordinate.x() % 2 == 0 && coordinate.y() % 2 == 1;
            boolean isAtHorizontalEdge = coordinate.y() % 2 == 0 && coordinate.x() % 2 == 1;
            if (!(isAtVerticalEdge || isAtHorizontalEdge)) {
                throw new IllegalArgumentException("Invalid coordinate - not any edge: " + coordinate);
            }

            return switch(direction) {
                case UP -> new TraversalDirection[]{NORTH_EAST, NORTH_SOUTH, NORTH_WEST};
                case DOWN -> new TraversalDirection[]{SOUTH_EAST, SOUTH_WEST, SOUTH_NORTH};
                case LEFT -> new TraversalDirection[]{WEST_EAST, WEST_NORTH, WEST_SOUTH};
                case RIGHT -> new TraversalDirection[]{EAST_WEST, EAST_NORTH, EAST_SOUTH};
            };
        }

        public static List<TraversalDirection> allFrom(Side side) {
            return switch(side) {
                case UP -> List.of(TraversalDirection.NORTH_EAST, TraversalDirection.NORTH_SOUTH, TraversalDirection.NORTH_WEST);
                case DOWN -> List.of(TraversalDirection.SOUTH_EAST, TraversalDirection.SOUTH_WEST, TraversalDirection.SOUTH_NORTH);
                case LEFT -> List.of(TraversalDirection.WEST_EAST, TraversalDirection.WEST_NORTH, TraversalDirection.WEST_SOUTH);
                case RIGHT -> List.of(TraversalDirection.EAST_WEST, TraversalDirection.EAST_NORTH, TraversalDirection.EAST_SOUTH);
            };
        }

        public TraversalDirection cacheKey() {
            return cacheKey == null ? this : cacheKey;
        }

        // Based on the double coordinates we follow: 0,0 is the topleft corner, 1,1 is the topleftmost room,
        // so all nodes where two doors touch each other are at (1 + 2n, 1 + 2n).
        // Furthermore, we're on a vertical edge (we can go east or west) if x() % 2 == 0 and y() % 2 == 1
        // and on a horizontal edge (we can go north or south) if y() % 2 == 0 and x() % 2 == 1
        public Coordinate next(Coordinate coordinate) {
            boolean isAtVerticalEdge = coordinate.x() % 2 == 0 && coordinate.y() % 2 == 1;
            boolean isAtHorizontalEdge = coordinate.y() % 2 == 0 && coordinate.x() % 2 == 1;
            if (!(isAtVerticalEdge || isAtHorizontalEdge)) throw new IllegalArgumentException("Invalid coordinate - not any edge: " + coordinate);

            return switch(this) {
                case NORTH_SOUTH -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel NORTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x(), coordinate.y() + 2);
                }
                case NORTH_EAST -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel NORTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() + 1, coordinate.y() + 1);
                }
                case NORTH_WEST -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel NORTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() - 1, coordinate.y() + 1);
                }
                case SOUTH_EAST -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel SOUTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() + 1, coordinate.y() - 1);
                }
                case SOUTH_NORTH -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel SOUTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x(), coordinate.y() - 2);
                }
                case SOUTH_WEST -> {
                    if (isAtVerticalEdge) throw new IllegalArgumentException("Not at a horizontal edge - can't travel SOUTH to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() - 1, coordinate.y() - 1);
                }
                case EAST_NORTH -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() - 1, coordinate.y() - 1);
                }
                case EAST_SOUTH -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() - 1, coordinate.y() + 1);
                }
                case EAST_WEST -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() - 2, coordinate.y());
                }
                case WEST_EAST -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() + 2, coordinate.y());
                }
                case WEST_NORTH -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() + 1, coordinate.y() - 1);
                }
                case WEST_SOUTH -> {
                    if (isAtHorizontalEdge) throw new IllegalArgumentException("Not at a vertical edge - can't travel EAST to anything from here: " + coordinate);
                    yield new Coordinate(coordinate.x() + 1, coordinate.y() + 1);
                }
            };
        }
    }
}
