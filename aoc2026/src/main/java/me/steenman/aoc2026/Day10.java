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
        final int result = day10.getResult();
        log.info("Result of the input map: {}", result);
    }

    private Day10(List<MapState> mapStates, List<RobotMap> maps) {
        this.mapStates = mapStates;
        this.maps = maps;
    }

    public int getResult() {
        if (mapStates.size() != maps.size()) throw new IllegalStateException("Map states and maps must have the same size");

        int cost = 1;

        for (int i = 0; i < mapStates.size(); i++) {
            MapState mapState = mapStates.get(i);
            RobotMap map = maps.get(i);
            cost *= solve(map, mapState);
        }

        return cost;
    }

    public int solve(RobotMap map, MapState initialMapState) {
        Map<MapState, Integer> lowestCostMap = new HashMap<>();
        PriorityQueue<MapState> priorityQueue = new PriorityQueue<>(Comparator.comparingInt(state -> state.estimatedCostRemaining));
        priorityQueue.add(initialMapState);

        int lowestCost = Integer.MAX_VALUE;

        while (!priorityQueue.isEmpty()) {
            MapState state = priorityQueue.poll();

            // log.info("made: {}, estimate: {}, map:\n{}", state.movesMade, estimateCost(state, map), map.print(state.robots));

            if (state.movesMade > lowestCost
                    || (lowestCostMap.containsKey(state) && state.movesMade >= lowestCostMap.get(state))) {
                // Discard candidate
                continue;
            }

            // Update cost map
            if (!lowestCostMap.containsKey(state) || state.movesMade < lowestCostMap.get(state)) {
                lowestCostMap.put(state, state.movesMade);
            }

            // Check if we're done
            if (state.robots.stream().allMatch(map::isShelter)) {
                lowestCost = state.movesMade;
                continue;
            }

            // Generate next candidates
            for (int i = 0; i < state.robots.size(); i++) {
                Coordinate coordinate = state.robots.get(i);

                // Don't move a robot out of a shelter
                if (map.isShelter(coordinate)) continue;

                for (Direction direction : Direction.values()) {
                    Coordinate next = direction.next(coordinate);
                    if (map.isPath(next) || map.isShelter(next) && !state.isOccupied(next)) {
                        priorityQueue.add(state.moveRobot(map, i, direction));
                    }
                }
            }
        }

        return lowestCost;
    }

//    private int estimateCost(MapState state, RobotMap map) {
//        List<Coordinate> shelterLocations = map.shelters();
//
//        int cost = state.movesMade;
//        for (Coordinate robot : state.robots) {
//            int closestShelterDistance = Integer.MAX_VALUE;
//            for (Coordinate shelter : shelterLocations) {
//                closestShelterDistance = Math.min(closestShelterDistance, robot.distance(shelter));
//            }
//
//            // Let's give a small bonus for being in a shelter
//            // cost += closestShelterDistance == 0 ? -5 : closestShelterDistance;
//             cost += closestShelterDistance;
//        }
//
//        return cost;
//    }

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

        return new Day10(mapStates, maps);
    }

    private record MapState(List<Coordinate> robots, int movesMade, int estimatedCostRemaining) {
        public static MapState from(RobotMap map) {
            List<Coordinate> robots = new ArrayList<>(map.startLocations());
            return new MapState(robots, 0, Integer.MAX_VALUE);
        }

        public MapState moveRobot(RobotMap map, int robotIndex, Direction direction) {
            Coordinate robot = robots.get(robotIndex);
            Coordinate nextLocation = direction.next(robot);

            List<Coordinate> updatedRobots = new ArrayList<>(robots);
            updatedRobots.set(robotIndex, nextLocation);

            int newMovesMade = movesMade + 1;
            int updatedCostEstimate = estimateCost(map, updatedRobots) + newMovesMade;
            return new MapState(updatedRobots, newMovesMade, updatedCostEstimate);
        }

        private int estimateCost(RobotMap map, List<Coordinate> robots) {
            List<Coordinate> shelterLocations = map.shelters();

            int cost = 0;
            for (Coordinate robot : robots) {
                int closestShelterDistance = Integer.MAX_VALUE;
                for (Coordinate shelter : shelterLocations) {
                    closestShelterDistance = Math.min(closestShelterDistance, robot.distance(shelter));
                }

                // Let's give a small bonus for being in a shelter
                // cost += closestShelterDistance == 0 ? -5 : closestShelterDistance;
                cost += closestShelterDistance;
            }

            return cost;
        }

        public boolean isOccupied(Coordinate coordinate) {
            return robots.contains(coordinate);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;

            MapState mapState = (MapState) o;
            return robots.equals(mapState.robots);
        }

        @Override
        public int hashCode() {
            return robots.hashCode();
        }
    }

    private record RobotMap(List<Character> map, int mapWidth, int mapHeight, List<Coordinate> shelters, List<Coordinate> startLocations) {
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

            return new RobotMap(map, mapWidth, trimmed.length() / mapWidth, shelters, startLocations);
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
