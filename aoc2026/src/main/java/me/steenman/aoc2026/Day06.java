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
            log.info("{} parsed to {}, groupCount={}", line, groups, matcher.groupCount());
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
        // Time to sort this mess out! Find the four corners, then find the light with equal distance to each.
        List<Light> corners = new ArrayList<>();
        for (Light light : lights.values()) {
            if (light.numberOfConnections() == 2) {
                corners.add(light);
            }
        }

        if (corners.size() != 4) {
            throw new IllegalStateException("Invalid number of corners found: %d (%s)".formatted(corners.size(), corners));
        }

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

//            log.info("Exploring {} with distance {}", s, distance);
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

    record Light(int value, Set<Integer> connections) {

        public int numberOfConnections() {
            return connections.size();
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
    }
}
