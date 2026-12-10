package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc2026.model.Coordinate;
import me.steenman.aoc2026.model.Direction;
import me.steenman.aoc2026.util.FileUtils;

import java.util.*;

@Slf4j
public class Day10 {

    private static final char ROBOT = '@';
    private static final char PATH = '.';
    private static final char WALL = '#';
    private static final char SHELTER = 'S';

    private final List<MapState> mapStates;
    private final List<RobotMap> maps;

    static void main() {
        String input = FileUtils.readInputAsString("day10");

        final Day10 day10 = Day10.from(input);

        long result = day10.getResultWithDirectedCast();
        log.info("Result of the input map in singlecast mode: {}", result);

        result = day10.getResultWithBroadcast();
        log.info("Result of the input map in broadcast mode: {}", result);
    }

    private Day10(List<MapState> mapStates, List<RobotMap> maps) {
        this.mapStates = mapStates;
        this.maps = maps;
    }

    public static Day10 from(String regions) {
        List<RobotMap> maps = new ArrayList<>();
        List<MapState> mapStates = new ArrayList<>();
        List<String> lines = regions.lines().toList();
        StringBuilder mapBuilder = new StringBuilder();
        int mapWidth = -1;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() && !mapBuilder.isEmpty()) {
                RobotMap robotMap = RobotMap.from(mapWidth, mapBuilder.toString());
                maps.add(robotMap);
                mapStates.add(MapState.from(robotMap));
                mapBuilder.delete(0, mapBuilder.length());
                mapWidth = -1;
                continue;
            }

            if (mapWidth == -1) {
                mapWidth = trimmed.length();
            } else if (trimmed.length() != mapWidth) {
                throw new IllegalArgumentException("Map width is inconsistent");
            }

            mapBuilder.append(line);
        }
        if (!mapBuilder.isEmpty()) {
            RobotMap robotMap = RobotMap.from(mapWidth, mapBuilder.toString());
            maps.add(robotMap);
            mapStates.add(MapState.from(robotMap));
        }

        if (log.isDebugEnabled()) {
            for (RobotMap map : maps) {
                log.debug("Map cost: \n{}", map.printCostEstimates());
            }
        }

        return new Day10(mapStates, maps);
    }

    public long getResultWithDirectedCast() {
        if (mapStates.size() != maps.size()) throw new IllegalStateException("Map states and maps must have the same size");

        long cost = 1;

        for (int i = 0; i < mapStates.size(); i++) {
            MapState mapState = mapStates.get(i);
            RobotMap map = maps.get(i);
            int mapCost = solve(map, mapState);
            log.info("Solved map {} in {} moves", i, mapCost);
            cost *= mapCost;
        }

        return cost;
    }

    public long getResultWithBroadcast() {
        if (mapStates.size() != maps.size()) throw new IllegalStateException("Map states and maps must have the same size");

        long cost = 1;

        for (int i = 0; i < mapStates.size(); i++) {
            MapState mapState = mapStates.get(i);
            RobotMap map = maps.get(i);
            int mapCost = solveBroadcast(map, mapState);
            log.info("Solved map {} in {} moves", i, mapCost);
            cost *= mapCost;
        }

        return cost;
    }

    private int solve(RobotMap map, MapState initialMapState) {
        Map<MapStateKey, Integer> lowestCostMap = new HashMap<>();
        PriorityQueue<MapState> priorityQueue = new PriorityQueue<>(
                Comparator
                        .comparingInt((MapState state) -> state.estimatedCostRemaining)
                        .thenComparingInt(state -> -state.movesMade)
        );
        priorityQueue.add(initialMapState);

        while (!priorityQueue.isEmpty()) {
            MapState state = priorityQueue.poll();

            // Check if we're done
            if (state.robots.stream().allMatch(map::isShelter)) {
                return state.movesMade;
            }

            // Generate next candidates
            for (int i = 0; i < state.robots.size(); i++) {
                Coordinate coordinate = state.robots.get(i);

                // Don't move a robot out of a shelter
                if (map.isShelter(coordinate)) continue;

                for (Direction direction : Direction.values()) {
                    Coordinate next = direction.next(coordinate);
                    if (map.isTraversable(next) && !state.isOccupied(next)) {
                        MapState candidate = state.moveRobot(map, i, direction);
                        MapStateKey candidateKey = MapStateKey.from(candidate);
                        Integer knownCandidateCost = lowestCostMap.get(candidateKey);
                        if (knownCandidateCost != null && candidate.movesMade >= knownCandidateCost) {
                            // Discard candidate
                            continue;
                        }

                        lowestCostMap.put(candidateKey, candidate.movesMade);
                        priorityQueue.add(candidate);
                    }
                }
            }
        }

        return Integer.MAX_VALUE;
    }

    private int solveBroadcast(RobotMap map, MapState initialMapState) {
        Map<MapStateKey, Integer> lowestCostMap = new HashMap<>();
        PriorityQueue<MapState> priorityQueue = new PriorityQueue<>(
                Comparator
                        .comparingInt((MapState state) -> state.estimatedCostRemaining)
                        .thenComparingInt(state -> -state.movesMade)
        );
        priorityQueue.add(initialMapState);

        while (!priorityQueue.isEmpty()) {
            MapState state = priorityQueue.poll();

            // Check if we're done
            if (state.robots.stream().allMatch(map::isShelter)) {
                return state.movesMade;
            }

            // Generate next candidates
            for (Direction direction : Direction.values()) {
                MapState candidate = state.moveAllRobots(map, direction);
                if (candidate.robots.equals(state.robots)) continue;

                MapStateKey candidateKey = MapStateKey.from(candidate);
                Integer knownCandidateCost = lowestCostMap.get(candidateKey);
                if (knownCandidateCost != null && candidate.movesMade >= knownCandidateCost) {
                    // Discard candidate
                    continue;
                }

                lowestCostMap.put(candidateKey, candidate.movesMade);
                priorityQueue.add(candidate);
            }
        }

        return Integer.MAX_VALUE;
    }

    private record MapState(List<Coordinate> robots, int movesMade, int estimatedCostRemaining, List<Direction> broadcastHistory) {
        public static MapState from(RobotMap map) {
            List<Coordinate> robots = new ArrayList<>(map.startLocations());

            int costEstimate = 0;
            for (Coordinate updatedRobot : robots) {
                costEstimate += map.tileEstimates.get(updatedRobot);
            }

            return new MapState(robots, 0, costEstimate, List.of());
        }

        public MapState moveRobot(RobotMap map, int robotIndex, Direction direction) {
            Coordinate robot = robots.get(robotIndex);
            Coordinate nextLocation = direction.next(robot);

            List<Coordinate> updatedRobots = new ArrayList<>(robots);
            updatedRobots.set(robotIndex, nextLocation);

            int newMovesMade = movesMade + 1;
            int costEstimate = newMovesMade;
            for (Coordinate updatedRobot : updatedRobots) {
                costEstimate += map.tileEstimates.get(updatedRobot);
            }

            return new MapState(updatedRobots, newMovesMade, costEstimate, broadcastHistory);
        }

        public MapState moveAllRobots(RobotMap map, Direction direction) {
            List<Coordinate> updatedRobots = new ArrayList<>(robots);

            for (int i = 0; i < robots.size(); i++) {
                Coordinate robot = robots.get(i);
                Coordinate nextLocation = direction.next(robot);
                if (map.isTraversable(nextLocation) && !isOccupied(nextLocation)) {
                    updatedRobots.set(i, nextLocation);
                } else {
                    updatedRobots.set(i, robot);
                }
            }

            int newMovesMade = movesMade + 1;
            int highestIndividualCost = 0;
            for (Coordinate updatedRobot : updatedRobots) {
                highestIndividualCost = Math.max(highestIndividualCost, map.tileEstimates.get(updatedRobot));
            }
            int costEstimate = newMovesMade + highestIndividualCost;

            List<Direction> broadcastHistory = new ArrayList<>(this.broadcastHistory);
            broadcastHistory.add(direction);

            return new MapState(updatedRobots, newMovesMade, costEstimate, broadcastHistory);
        }

        public boolean isOccupied(Coordinate coordinate) {
            return robots.contains(coordinate);
        }
    }

    private record MapStateKey(List<Coordinate> robots) {
        public MapStateKey {
            robots = robots.stream()
                    .sorted(Coordinate::compareTo)
                    .toList();
        }

        public static MapStateKey from(MapState state) {
            return new MapStateKey(state.robots());
        }
    }

    private record RobotMap(
            List<Character> map,
            int mapWidth,
            int mapHeight,
            List<Coordinate> shelters,
            List<Coordinate> startLocations,
            Map<Coordinate, Integer> tileEstimates
    ) {
        public static RobotMap from(int mapWidth, String input) {
            String trimmed = input.trim().replaceAll("\\s", "");
            List<Character> map = trimmed.chars().mapToObj(c -> (char) c).toList();

            List<Coordinate> shelters = new ArrayList<>();
            List<Coordinate> startLocations = new ArrayList<>();

            for (int i = 0; i < map.size(); i++) {
                char c = map.get(i);
                if (c == SHELTER) {
                    shelters.add(new Coordinate(i % mapWidth, i / mapWidth));
                } else if (c == ROBOT) {
                    startLocations.add(new Coordinate(i % mapWidth, i / mapWidth));
                }
            }

            Map<Coordinate, Integer> tileEstimates = new HashMap<>(map.size());

            int tileCost = 0;
            Set<Coordinate> nextSet = new HashSet<>();
            Queue<Coordinate> queue = new ArrayDeque<>(shelters);
            while (true) {
                while (!queue.isEmpty()) {
                    Coordinate tile = queue.poll();
                    tileEstimates.put(tile, tileCost);

                    for (Direction direction : Direction.values()) {
                        Coordinate next = direction.next(tile);
                        char nextTile = map.get(next.x() + next.y() * mapWidth);
                        if (nextTile == WALL || tileEstimates.containsKey(next)) continue;
                        nextSet.add(next);
                    }
                }

                if (nextSet.isEmpty()) break;

                queue.addAll(nextSet);
                nextSet.clear();
                tileCost += 1;
            }

            return new RobotMap(
                    map,
                    mapWidth,
                    trimmed.length() / mapWidth,
                    shelters,
                    startLocations,
                    tileEstimates
            );
        }

        public String toString() {
            return print(List.of());
        }

        public String print(List<Coordinate> robotLocations) {
            StringBuilder builder = new StringBuilder();
            for (int y = 0; y < mapHeight; y++) {
                for (int x = 0; x < mapWidth; x++) {
                    char c = map.get(x + y * mapWidth);
                    if (robotLocations.contains(new Coordinate(x, y))) {
                        c = ROBOT;
                    } else if (c == ROBOT) {
                        c = PATH;
                    }
                    builder.append(c);
                }
                builder.append("\n");
            }
            return builder.toString();
        }

        public String printCostEstimates() {
            StringBuilder builder = new StringBuilder();
            for (int y = 0; y < mapHeight; y++) {
                for (int x = 0; x < mapWidth; x++) {
                    Coordinate coordinate = new Coordinate(x, y);

                    char c = map.get(x + y * mapWidth);
                    if (tileEstimates.containsKey(coordinate) && c == WALL) {
                        throw new IllegalStateException("Tile estimate for wall at " + coordinate);
                    }

                    if (c == WALL) {
                        builder.append(" ").append(WALL).append(WALL).append(" ");
                    } else if (c == SHELTER) {
                        builder.append(' ').append(SHELTER).append(SHELTER).append(' ');
                    } else {
                        Integer cost = tileEstimates.get(coordinate);
                        if (cost > 999) throw new IllegalStateException("Tile estimate for coordinate " + coordinate + " is too high: " + cost);
                        else if (cost > 99) builder.append(" ").append(cost);
                        else if (cost > 9) builder.append(" ").append(cost).append(" ");
                        else builder.append("  ").append(cost).append(" ");
                    }
                }
                builder.append("\n");
            }
            return builder.toString();
        }

        public boolean isTraversable(Coordinate coordinate) {
            return getCharacter(coordinate) != WALL;
        }

        public boolean isPath(Coordinate coordinate) {
            return getCharacter(coordinate) == PATH;
        }

        public boolean isShelter(Coordinate coordinate) {
            return getCharacter(coordinate) == SHELTER;
        }

        private Character getCharacter(Coordinate coordinate) {
            return map.get(coordinate.x() + coordinate.y() * mapWidth);
        }
    }
}
