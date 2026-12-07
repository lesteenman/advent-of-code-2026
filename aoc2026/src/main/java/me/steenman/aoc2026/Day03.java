package me.steenman.aoc2026;

public class Day03 {
    public static int solve(String map) {
        char[][] grid = parseMap(map);

        int count = 0;

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] != '#') continue;

                int maxGridSize = Math.min(grid.length - r - 1, grid[r].length - c - 1);
                for (int s = 1; s <= maxGridSize; s++) {
                    if (grid[r + s][c] == '#' && grid[r][c + s] == '#' && grid[r + s][c + s] == '#') {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    private static char[][] parseMap(String map) {
        String trimmed = map.trim();
        return trimmed.lines().map(String::trim).map(String::toCharArray).toArray(char[][]::new);
    }

    static void main() {
        String input = """
                """;
        System.out.println(solve(input));
    }

}
