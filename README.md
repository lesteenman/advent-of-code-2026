# Advent of Code

My Advent of Code solutions in Java, one package per year (`me.steenman.aoc.y2026`, …). Built with Maven on Java 25.

## Puzzle inputs are not in this repo

Advent of Code asks people not to share their puzzle inputs, so `input.txt` files are git-ignored.

To run a day's `main` method, paste your input from `https://adventofcode.com/<year>/day/<day>/input` into:

```
src/main/resources/<year>/dayNN/input.txt
```

for example `src/main/resources/2026/day07/input.txt`. That is where `FileUtils.readInput(year, day)` looks; if the file is missing, the error message gives the exact path.

A few puzzles give their input inline in the puzzle text rather than as a download. Paste it into the same `input.txt`; the `main` method of that day says what it expects (for example, Day 8 of 2026 takes the seed on the first line and the start position on the second).

## Examples and tests

Examples from the puzzle texts, used by the unit tests, are committed under `src/test/resources/<year>/dayNN/` and read with `FileUtils.readResource(year, day, filename)`. Tests that need your personal input (such as the Day 11 performance test of 2026) are skipped when it is missing.

```
mvn test                     # all tests
mvn test -Dtest=Day07Test    # one day
```
