package me.steenman.aoc.y2026;

import lombok.extern.slf4j.Slf4j;
import me.steenman.aoc.util.FileUtils;

@Slf4j
public class Day03 {

    public static int solve(String map, boolean includeRotations) {
        char[][] grid = parseMap(map);

        int count = 0;
        int maxGridSize = Math.min(grid.length - 1, grid[0].length - 1);

        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                for (int size = 1; size <= maxGridSize; size++) {
                    for (int rotation = 0; rotation < (includeRotations ? size : 1); rotation += 1) {
                        int tlRow = r;
                        int tlCol = c + rotation;

                        int blRow = r + size - rotation;
                        int blCol = c;

                        int trRow = r + rotation;
                        int trCol = c + size;

                        int brRow = r + size;
                        int brCol = c + size - rotation;

//                        System.out.printf("Checking (s=%s,r=%s,or=[%s,%s]): tl=[%s,%s],bl=[%s,%s],tr=[%s,%s],br=[%s,%s]%n",
//                                size, rotation,
//                                r, c,
//                                tlRow, tlCol,
//                                blRow, blCol,
//                                trRow, trCol,
//                                brRow, brCol);
                        try {
                            char topLeft = grid[tlRow][tlCol];
                            char bottomLeft = grid[blRow][blCol];
                            char topRight = grid[trRow][trCol];
                            char bottomRight = grid[brRow][brCol];
                            if (topLeft == '#' && bottomLeft == '#' && topRight == '#' && bottomRight == '#') {
//                                System.out.println("Found square!");
                                count++;
                            }
                        } catch (ArrayIndexOutOfBoundsException _) {
//                            System.out.printf("Skipping rotation=%s because one corner ends up outside the grid%n", rotation);
                        }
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
        String input = FileUtils.readInput(2026, 3);
        log.info("result: {}", solve(input, true));
    }

}
