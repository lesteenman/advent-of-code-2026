package me.steenman.aoc.y2026;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day01Test {

    @Test
    void testDay1() {
        int result = Day01.perform("demo-input.txt", true);
        assertThat(result).isEqualTo(186276);
    }

    @Test
    void testDay1LeastCommon() {
        int result = Day01.perform("demo-input.txt", false);
        assertThat(result).isEqualTo(193050);
    }
}