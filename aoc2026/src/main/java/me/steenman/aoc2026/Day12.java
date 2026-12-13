package me.steenman.aoc2026;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.model.Coordinate;
import me.steenman.aoc2026.model.Direction;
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

        public TraversalDirection getCacheKey() {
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
                    log.info("Room: " + roomId);
                    log.info("Recursive map:");
                    printRecursiveMap(room);
                    log.info("");

                    log.info("Room map:");
                    printRoomMap(room);
                    log.info("");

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

        HashMap<RoomAtLevel, Map<TraversalDirection, Long>> traversalDistanceCache = new HashMap<>();
        for (Room room : roomDefinitions.values()) {
            Map<TraversalDirection, Long> traversalCosts = getTraversalCosts(room);
            traversalDistanceCache.put(new RoomAtLevel(room.id, 0, room), traversalCosts);
        }

        return new Day12(traversalDistanceCache, roomDefinitions);
    }

    public long getFewestStepsToTraverse(int recursiveExpansions, char startingRoom) {
        RoomAtLevel initialRoomAtLevel = new RoomAtLevel(startingRoom, recursiveExpansions, roomDefinitions.get(startingRoom));
        Map<TraversalDirection, Long> traversalCosts = getTraversalCosts(initialRoomAtLevel, false);

        return traversalCosts.get(TraversalDirection.EAST_WEST);
    }

    private Map<TraversalDirection, Long> getTraversalCosts(RoomAtLevel initialRoomAtLevel, boolean middleOnly) {
        if (distanceCache.containsKey(initialRoomAtLevel)) return distanceCache.get(initialRoomAtLevel);

        int roomSize = initialRoomAtLevel.room.size;

        Map<Coordinate, Long> distanceMap = new HashMap<>();
        Set<Candidate> nextSet = new HashSet<>();
        Queue<Candidate> queue = new LinkedList<>();

        // We do Dijkstra from one direction at a time.
        for (Direction startingDirection : Direction.values()) {
            if (middleOnly) {
                int x;
                if (startingDirection == Direction.LEFT) x = 0;
                else if (startingDirection == Direction.RIGHT) x = roomSize - 1;
                else x = roomSize / 2;

                int y;
                if (startingDirection == Direction.UP) y = 0;
                else if (startingDirection == Direction.DOWN) y = roomSize - 1;
                else y = roomSize / 2;

                queue.add(new Candidate(0, new Coordinate(x, y)));
            } else {
                for (int i = 0; i < initialRoomAtLevel.room.size; i++) {
                    int x;
                    if (startingDirection == Direction.LEFT) x = 0;
                    else if (startingDirection == Direction.RIGHT) x = roomSize - 1;
                    else x = 1 + i * 2;

                    int y;
                    if (startingDirection == Direction.UP) y = 0;
                    else if (startingDirection == Direction.DOWN) y = roomSize - 1;
                    else y = 1 + i * 2;

                    queue.add(new Candidate(0, new Coordinate(x, y)));
                }
            }

            Map<Direction, Long> lowestDistances = new HashMap<>();
            for (Direction direction : Direction.values()) {
                if (direction == startingDirection) lowestDistances.put(direction, 0L);
                else lowestDistances.put(direction, Long.MAX_VALUE);
            }

            while (true) {
                while (!queue.isEmpty()) {
                    Candidate candidate = queue.poll();
                    char tileChar = initialRoomAtLevel.room.charAtRecursiveMap(new Coordinate((candidate.coordinate.x() - 1) / 2, (candidate.coordinate.y() - 1) / 2));

                    // If we reached an edge, update the best distances we found
                    if (candidate.coordinate.x() == 0) {
                        if (startingDirection != Direction.LEFT) {
                            lowestDistances.put(Direction.LEFT, Math.min(lowestDistances.get(Direction.LEFT), candidate.cost));
                        }
                    } else if (candidate.coordinate.x() == 1 + roomSize * 2) {
                        if (startingDirection != Direction.RIGHT) {
                            lowestDistances.put(Direction.RIGHT, Math.min(lowestDistances.get(Direction.RIGHT), candidate.cost));
                        }
                    } else if (candidate.coordinate.y() == 0) {
                        if (startingDirection != Direction.UP) {
                            lowestDistances.put(Direction.UP, Math.min(lowestDistances.get(Direction.UP), candidate.cost));
                        }
                    } else if (candidate.coordinate.y() == 1 + roomSize * 2) {
                        if (startingDirection != Direction.DOWN) {
                            lowestDistances.put(Direction.DOWN, Math.min(lowestDistances.get(Direction.DOWN), candidate.cost));
                        }
                    }

                    // TODO:
                    // - Determine the RoomState we're on right now
                    // - Determine the cost to travel in any direction
                    // - Add that direction to the queue, along with the cost to reach it
                    // - And of course, change the queue to a PriorityQueue
                    RoomAtLevel candidateRoomAtLevel = new RoomAtLevel(tileChar, initialRoomAtLevel.expansionsToGo - 1, roomDefinitions.get(tileChar));
                    Map<TraversalDirection, Long> costsToTraverse = getTraversalCosts(candidateRoomAtLevel, true);
                    for (TraversalDirection traversalDirection : TraversalDirection.values()) {
                        Coordinate nextCoordinate = traversalDirection.next(candidate.coordinate);

                        // Skip candidate if it's off the map
                        if (nextCoordinate.x() < 0 || nextCoordinate.x() >= roomSize || nextCoordinate.y() < 0 || nextCoordinate.y() >= roomSize) continue;

                        if (distanceMap.containsKey(nextCoordinate) && distanceMap.get(nextCoordinate) <= candidate.cost) continue;
                        Long costToTraverse = costsToTraverse.get(traversalDirection.cacheKey);
                        long totalDistanceToCandidate = candidate.cost + costToTraverse;
                        distanceMap.put(nextCoordinate, totalDistanceToCandidate);
                        nextSet.add(new Candidate(totalDistanceToCandidate, nextCoordinate));
                    }
                }

                if (nextSet.isEmpty()) break;
                queue.addAll(nextSet);
                nextSet.clear();
            }

            // So now we should be done and have a full distance map
            throw new IllegalStateException("Unimplemented");


//            distanceMap.clear();
        }

        throw new IllegalStateException("Unimplemented");
    }

    private static Map<TraversalDirection, Long> getTraversalCosts(Room room) {
        final Map<TraversalDirection, Long> traversalMap = new HashMap<>();

        // Determine and cache distance for every direction on this roomMap
        int roomMiddle = room.size / 2;

        Map<Coordinate, Long> distanceMap = new HashMap<>();
        Set<Coordinate> nextSet = new HashSet<>();
        Queue<Coordinate> queue = new LinkedList<>();

        // First, Dijkstra from east. Distance is the tile value at each edge.
        long distance = 1L;
        queue.add(new Coordinate(0, roomMiddle));
        while (true) {
            while (!queue.isEmpty()) {
                Coordinate tile = queue.poll();
                distanceMap.put(tile, distance);

                for (Direction direction : Direction.values()) {
                    Coordinate next = direction.next(tile);
                    if (distanceMap.containsKey(next)) continue;
                    if (room.isWall(next)) continue;
                    nextSet.add(next);
                }
            }
            if (nextSet.isEmpty()) break;

            queue.addAll(nextSet);
            nextSet.clear();

            distance += 1;
        }
        printDistanceMap(room, distanceMap);

        traversalMap.put(TraversalDirection.EAST_WEST, distanceMap.get(new Coordinate(room.size - 1, roomMiddle)));
        traversalMap.put(TraversalDirection.NORTH_WEST, distanceMap.get(new Coordinate(roomMiddle, 0)));
        traversalMap.put(TraversalDirection.SOUTH_WEST, distanceMap.get(new Coordinate(roomMiddle, room.size - 1)));

        // Next, Dijkstra from west. Remaining distances can be found on the north and southmost tiles.
        distance = 1;
        distanceMap.clear();
        queue.add(new Coordinate(room.size - 1, roomMiddle));
        while (!queue.isEmpty()) {
            while (!queue.isEmpty()) {
                Coordinate tile = queue.poll();
                distanceMap.put(tile, distance);

                for (Direction direction : Direction.values()) {
                    Coordinate next = direction.next(tile);
                    if (distanceMap.containsKey(next)) continue;
                    if (room.isWall(next)) continue;
                    nextSet.add(next);
                }
            }
            if (nextSet.isEmpty()) break;

            queue.addAll(nextSet);
            nextSet.clear();

            distance += 1;
        }
        printDistanceMap(room, distanceMap);

        traversalMap.put(TraversalDirection.NORTH_EAST, distanceMap.get(new Coordinate(roomMiddle, 0)));
        traversalMap.put(TraversalDirection.SOUTH_EAST, distanceMap.get(new Coordinate(roomMiddle, room.size - 1)));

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
                char c = room.recursiveMap.charAt(idx);
                line.append(c);
            }
            log.info(line.toString());
        }
    }

    private record Room(char id, int size, String recursiveMap, String roomMap) {
        public Integer coordinateToLong(int x, int y) {
            return (y * size) + x;
        }

        public boolean isWall(Coordinate coordinate) {
            return charAtRoomMap(coordinate) == WALL;
        }

        public char charAtRecursiveMap(Coordinate coordinate) {
            return charAtMap(coordinate, recursiveMap);
        }

        public char charAtRoomMap(Coordinate coordinate) {
            return charAtMap(coordinate, roomMap);
        }

        private char charAtMap(Coordinate coordinate, String recursiveMap) {
            if (coordinate.x() < 0 || coordinate.x() >= size) return WALL;
            if (coordinate.y() < 0 || coordinate.y() >= size) return WALL;
            int i = coordinateToLong(coordinate.x(), coordinate.y());
            return recursiveMap.charAt(i);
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

    private record Candidate(long cost, Coordinate coordinate) {}
}
