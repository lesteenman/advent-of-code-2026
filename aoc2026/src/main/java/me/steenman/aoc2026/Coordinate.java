package me.steenman.aoc2026;

public record Coordinate(int x, int y) {
    public Coordinate add(Coordinate coordinate) {
        return new Coordinate(x + coordinate.x, y + coordinate.y);
    }
}
