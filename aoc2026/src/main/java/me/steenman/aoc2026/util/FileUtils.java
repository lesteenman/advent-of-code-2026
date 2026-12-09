package me.steenman.aoc2026.util;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUtils {
    public static String readInputAsString(String inputFile) {
        final Path path;
        try {
            URL systemResource = ClassLoader.getSystemResource(inputFile + "/input.txt");
            path = Path.of(systemResource.toURI());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Could not read grid file", e);
        }

        final String input;
        try {
            input = Files.readString(path);
        } catch (IOException e) {
            throw new RuntimeException("Could not read grid file", e);
        }

        return input;
    }
}
