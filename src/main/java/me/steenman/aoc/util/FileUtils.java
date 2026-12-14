package me.steenman.aoc.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Reads per-day files from the classpath, laid out as {@code <year>/dayNN/<filename>}.
 * <p>
 * Puzzle inputs live in {@code src/main/resources/<year>/dayNN/input.txt} and are not committed (see README).
 * Examples used by tests live in {@code src/test/resources/<year>/dayNN/}.
 */
public final class FileUtils {
    private static final String INPUT_FILE = "input.txt";

    private FileUtils() {
    }

    /**
     * Reads your personal puzzle input for the given day.
     */
    public static String readInput(int year, int day) {
        return readResource(year, day, INPUT_FILE);
    }

    /**
     * Whether your personal puzzle input for the given day is present, for tests that need it.
     */
    public static boolean hasInput(int year, int day) {
        return FileUtils.class.getClassLoader().getResource(resourcePath(year, day, INPUT_FILE)) != null;
    }

    /**
     * Reads any file in the given day's resource folder, such as an example from the test resources.
     */
    public static String readResource(int year, int day, String filename) {
        String path = resourcePath(year, day, filename);
        try (InputStream in = FileUtils.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException(INPUT_FILE.equals(filename)
                        ? "Puzzle input not found. Paste your input from https://adventofcode.com/%d/day/%d/input into src/main/resources/%s".formatted(year, day, path)
                        : "Resource %s not found on the classpath".formatted(path));
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    private static String resourcePath(int year, int day, String filename) {
        return "%d/day%02d/%s".formatted(year, day, filename);
    }
}
