package me.steenman.aoc2026.model;

public record Coordinate(int x, int y) implements Comparable<Coordinate> {
    public Coordinate add(Coordinate coordinate) {
        return new Coordinate(x + coordinate.x, y + coordinate.y);
    }

    public int distance(Coordinate target) {
        return Math.abs(x - target.x) + Math.abs(y - target.y);
    }

    @Override
    public int compareTo(Coordinate o) {
        return x == o.x ? y - o.y : x - o.x;
    }
}
