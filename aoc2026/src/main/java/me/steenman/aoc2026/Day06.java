package me.steenman.aoc2026;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class Day06 {

    private final Map<Integer, Light> lights;
    private int gridSize;
    private int middleLightDistance;

    private static final Pattern LIGHT_PATTERN = Pattern.compile("(?<val>\\d+)-(?<conns>(\\d+,)*\\d+)");

    public Day06() {
        lights = new HashMap<>();
    }

    public void parse(String input) {
        lights.clear();

        input.lines().forEach(line -> {
            Matcher matcher = LIGHT_PATTERN.matcher(line);
            Map<String, Integer> groups = matcher.namedGroups();
            if (!matcher.matches()) {
                throw new IllegalArgumentException("Invalid input line: " + line);
            }
            log.debug("{} parsed to {}, groupCount={}", line, groups, matcher.groupCount());
            int value = Integer.parseInt(matcher.group(1));
            Set<Integer> connectionValues = Arrays.stream(matcher.group(2).split(","))
                    .map(Integer::parseInt)
                    .collect(Collectors.toSet());

            Light light = lights.computeIfAbsent(value, (_) -> new Light(value, new HashSet<>()));

            for (Integer connection : connectionValues) {
                lights.putIfAbsent(connection, new Light(connection, new HashSet<>()));

                lights.get(connection).connections.add(value);
                light.connections.add(connection);
            }
        });

        gridSize = (int) Math.sqrt(lights.size());
        middleLightDistance = gridSize - 1;
        log.info("Received {} lights, so grid should be {} x {}, and the distance from the middle light to all corners should be {}",
                lights.size(), gridSize, gridSize, middleLightDistance);
    }

    public int getMiddleLight() {
        List<Light> corners = findCorners();

        log.info("Corner lights: {}", corners);

        for (Light light : lights.values()) {
            if (corners.contains(light)) continue;
            boolean isCenter = testForCenter(light, corners);

            if (isCenter) {
                return light.value;
            }
        }

        throw new IllegalStateException("No middle light found!");
    }

    private List<Light> findCorners() {
        List<Light> corners = new ArrayList<>();
        for (Light light : lights.values()) {
            if (light.numberOfConnections() == 2) {
                corners.add(light);
            }
        }

        if (corners.size() != 4) {
            throw new IllegalStateException("Invalid number of corners found: %d (%s)".formatted(corners.size(), corners));
        }
        return corners;
    }

    private boolean testForCenter(Light current, Collection<Light> corners) {
        Queue<Light> candidates = new ArrayDeque<>(current.connections()
                .stream()
                .map(lights::get)
                .toList());
        Set<Light> nextCandidates = new HashSet<>();
        Set<Integer> visited = new HashSet<>();
        int distance = 0;

        while (!candidates.isEmpty()) {
            distance += 1;
            if (distance > middleLightDistance) {
                return false;
            } else if (distance == middleLightDistance) {
                return (candidates.containsAll(corners));
            } else if (corners.stream().anyMatch(candidates::contains)) {
                return false;
            }

            while (!candidates.isEmpty()) {
                Light next = candidates.poll();
                visited.add(next.value());

                for (int connection : next.connections()) {
                    if (!visited.contains(connection)) {
                        nextCandidates.add(lights.get(connection));
                    }
                }
            }

            candidates.addAll(nextCandidates);
            nextCandidates.clear();
        }

        return false;
    }

    public Grid alignGrid(List<Alignment> alignments) {
        List<Light> corners = findCorners();
        int side = gridSize - 1;

        Map<Light, Set<Coordinate>> candidates = new HashMap<>();
        for (Light corner : corners) {
            candidates.put(corner, getCoordinates(alignments, corner));
            log.debug("Candidates for corner {}: {}", corner.value(), candidates.get(corner));
        }

        // The graph tells us which corner is opposite the first one (graph distance 2 * side);
        // the other two are adjacent to it.
        Light first = corners.getFirst();
        Light opposite = corners.stream()
                .filter(c -> distance(first, c) == 2 * side)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No opposite corner for " + first));
        List<Light> adjacent = corners.stream().filter(c -> c != first && c != opposite).toList();

        // Fixing one corner + the direction the square extends in fixes all other corners.
        // Check those exact positions against each corner's own candidate set.
        List<Grid> grids = new ArrayList<>();
        for (Coordinate p : candidates.get(first)) {
            for (int dy : new int[]{-side, side}) {
                for (int dx : new int[]{-side, side}) {
                    Coordinate diagonal = new Coordinate(p.y() + dy, p.x() + dx);
                    Coordinate alongY = new Coordinate(p.y() + dy, p.x());
                    Coordinate alongX = new Coordinate(p.y(), p.x() + dx);
                    if (!candidates.get(opposite).contains(diagonal)) continue;

                    // Two ways to assign the adjacent corners to the two remaining positions
                    for (int swap = 0; swap < 2; swap++) {
                        Light a = adjacent.get(swap);
                        Light b = adjacent.get(1 - swap);
                        if (candidates.get(a).contains(alongY) && candidates.get(b).contains(alongX)) {
                            grids.add(Grid.of(List.of(
                                    new Corner(first.value(), p),
                                    new Corner(opposite.value(), diagonal),
                                    new Corner(a.value(), alongY),
                                    new Corner(b.value(), alongX))));
                        }
                    }
                }
            }
        }

        if (grids.size() != 1) {
            throw new IllegalStateException("Expected exactly one grid placement, found %d: %s".formatted(grids.size(), grids));
        }
        log.info("Grid placed at: {}", grids.getFirst());
        return grids.getFirst();
    }

    public Coordinate alignCoordinates(Alignment alignment1, Alignment alignment2, Alignment alignment3, int targetLightValue) {
        Grid grid = alignGrid(List.of(alignment1, alignment2, alignment3));
        Light targetLight = lights.get(targetLightValue);

        int distanceFromTopLeft = distance(lights.get(grid.topLeft().light()), targetLight);
        int distanceFromTopRight = distance(lights.get(grid.topRight().light()), targetLight);

        // Offsets relative to the top-left corner, NOT absolute coordinates
        int dx = (distanceFromTopLeft - distanceFromTopRight + gridSize - 1) / 2;
        int dy = distanceFromTopLeft - dx;

        Coordinate topLeft = grid.topLeft().coordinate();
        return new Coordinate(topLeft.y() + dy, topLeft.x() + dx);
    }

    private Set<Coordinate> getCoordinates(List<Alignment> alignments, Light targetLight) {
        List<Integer> distances = alignments.stream()
                .map(a -> distance(lights.get(a.light), targetLight))
                .toList();
        log.debug("Distances: {}", distances);

        Set<Coordinate> candidates = new HashSet<>();
        Coordinate origin = alignments.getFirst().coordinate;
        int radius = distances.getFirst();

        for (int dx = -radius; dx <= radius; dx++) {
            int dy = radius - Math.abs(dx);
            // Both halves of the diamond (top and bottom); at the tips these coincide, the Set dedupes
            for (Coordinate guess : List.of(
                    new Coordinate(origin.y - dy, origin.x + dx),
                    new Coordinate(origin.y + dy, origin.x + dx))) {
                boolean isValid = true;
                for (int i = 0; i < alignments.size(); i++) {
                    if (guess.distance(alignments.get(i).coordinate) != distances.get(i)) {
                        isValid = false;
                        break;
                    }
                }
                if (isValid) {
                    candidates.add(guess);
                }
            }
        }

        return candidates;
    }

    private int distance(Light from, Light to) {
        Queue<Light> candidates = new ArrayDeque<>();
        candidates.add(from);

        Set<Light> nextCandidates = new HashSet<>();
        Set<Integer> visited = new HashSet<>();

        int distance = 0;
        while (!candidates.isEmpty()) {
            if (candidates.contains(to)) {
                return distance;
            }

            for (Light candidate : candidates) {
                visited.add(candidate.value);
                candidate.connections.stream()
                        .filter(c -> !visited.contains(c))
                        .forEach(c -> nextCandidates.add(lights.get(c)));
            }

            candidates.clear();
            candidates.addAll(nextCandidates);
            nextCandidates.clear();
            distance += 1;
        }

        throw new RuntimeException("No path found");
    }

    public record Light(int value, Set<Integer> connections) {

        public int numberOfConnections() {
            return connections.size();
        }
    }

    public record Coordinate(int y, int x) {
        public int distance(Coordinate coordinate) {
            return Math.abs(y - coordinate.y) + Math.abs(x - coordinate.x);
        }
    }

    public record Alignment(int light, Coordinate coordinate) {}

    public record Corner(int light, Coordinate coordinate) {}

    public record Grid(Corner topLeft, Corner topRight, Corner bottomLeft, Corner bottomRight) {
        /** Names four corners forming an axis-aligned square: "top" = smallest y, "left" = smallest x. */
        static Grid of(List<Corner> corners) {
            int minY = corners.stream().mapToInt(c -> c.coordinate().y()).min().orElseThrow();
            int minX = corners.stream().mapToInt(c -> c.coordinate().x()).min().orElseThrow();
            Corner tl = null, tr = null, bl = null, br = null;
            for (Corner c : corners) {
                boolean top = c.coordinate().y() == minY;
                boolean left = c.coordinate().x() == minX;
                if (top && left) tl = c;
                else if (top) tr = c;
                else if (left) bl = c;
                else br = c;
            }
            return new Grid(tl, tr, bl, br);
        }
    }

    static void main() {
        final Path path;
        try {
            path = Path.of(ClassLoader.getSystemResource("day06/input.txt").toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Could not read input file", e);
        }

        final String input;
        try {
            input = Files.readString(path);
        } catch (IOException e) {
            throw new RuntimeException("Coulud not read input file", e);
        }

        final Day06 day06 = new Day06();
        day06.parse(input);
        log.info("Middle light found at: {}", day06.getMiddleLight());

        log.info("Light 2026 is found at: {}", day06.alignCoordinates(
                new Alignment(1, new Coordinate(47, 30)),
                new Alignment(2, new Coordinate(29, 59)),
                new Alignment(3, new Coordinate(56, 35)),
                2026));
    }
}
