package me.steenman.aoc2026;

import me.steenman.aoc2026.Day06.Coordinate;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day06Test {

    @Test
    void test3x3Grid() {
        String input = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        Day06 day06 = new Day06();
        day06.parse(input);

        // When
        int middle = day06.getMiddleLight();

        // Then
        assertThat(middle).isEqualTo(6);
    }

    @Test
    void test3x3GridCoordinateAlignment() {
        String input = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        Day06 day06 = new Day06();
        day06.parse(input);

        // When
        Coordinate light2Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(1, 0)),
                new Day06.Alignment(2, new Coordinate(0, 2)),
                new Day06.Alignment(3, new Coordinate(2, 0)),
                2);
        Coordinate light7Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(1, 0)),
                new Day06.Alignment(2, new Coordinate(0, 2)),
                new Day06.Alignment(3, new Coordinate(2, 0)),
                7);

        // Then
        assertThat(light2Coordinate).isEqualTo(new Coordinate(0, 2));
        assertThat(light7Coordinate).isEqualTo(new Coordinate(2, 2));

        // When
        light2Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(1, 0)),
                new Day06.Alignment(2, new Coordinate(2, 2)),
                new Day06.Alignment(3, new Coordinate(0, 0)),
                2);

        light7Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(1, 0)),
                new Day06.Alignment(2, new Coordinate(2, 2)),
                new Day06.Alignment(3, new Coordinate(0, 0)),
                7);

        // Then
        assertThat(light2Coordinate).isEqualTo(new Coordinate(2, 2));
        assertThat(light7Coordinate).isEqualTo(new Coordinate(0, 2));
    }

    @Test
    void test3x3GridCoordinateAlignmentOffsetGrid() {
        String input = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        Day06 day06 = new Day06();
        day06.parse(input);

        // When
        Coordinate light2Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(11, 20)),
                new Day06.Alignment(2, new Coordinate(10, 22)),
                new Day06.Alignment(3, new Coordinate(12, 20)),
                2);
        Coordinate light7Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(11, 20)),
                new Day06.Alignment(2, new Coordinate(10, 22)),
                new Day06.Alignment(3, new Coordinate(12, 20)),
                7);
        Coordinate light4Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(11, 20)),
                new Day06.Alignment(2, new Coordinate(10, 22)),
                new Day06.Alignment(3, new Coordinate(12, 20)),
                4);

        // Then
        assertThat(light2Coordinate).isEqualTo(new Coordinate(10, 22));
        assertThat(light7Coordinate).isEqualTo(new Coordinate(12, 22));
        assertThat(light4Coordinate).isEqualTo(new Coordinate(10, 20));
    }

    @Test
    void text5x5GridLayout() {
        // Given:
        //  5--12-- 7-- 6--24
        //  |   |   |   |   |
        // 22-- 3-- 9-- 2-- 1
        //  |   |   |   |   |
        // 20--19--10--15--13
        //  |   |   |   |   |
        // 16--14--18-- 8--25
        //  |   |   |   |   |
        // 21--23--17--11-- 4
        String input = """
                3-22
                7-12,6,9
                17-18,11,23
                8-25
                16-20,21
                15-2,10,13,8
                4-25
                18-10,14,8
                14-16
                23-14,21
                12-3
                1-13,24
                9-10,3,2
                11-4,8
                10-19
                13-25
                6-24,2
                22-20,5
                5-12
                19-14,20,3
                2-1
                """;
        Day06 day06 = new Day06();
        day06.parse(input);

        // When
        Coordinate light10Coordinate = day06.alignCoordinates(
                new Day06.Alignment(1, new Coordinate(1, 4)),
                new Day06.Alignment(2, new Coordinate(1, 3)),
                new Day06.Alignment(8, new Coordinate(3, 3)),
                10);

        // Then
        assertThat(light10Coordinate).isEqualTo(new Coordinate(2, 2));
    }
}