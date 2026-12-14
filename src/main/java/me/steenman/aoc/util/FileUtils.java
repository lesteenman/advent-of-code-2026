package me.steenman.aoc.util;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUtils {
    public static String readInputAsString(String inputFile) {
        final String input = "input.txt";
        return readFileAsString(inputFile, input);
    }

    public static String readFileAsString(String pathPrefix, String filename) {
        final Path path;
        try {
            String fullPath = pathPrefix + "/" + filename;
            URL systemResource = ClassLoader.getSystemResource(fullPath);
            if (systemResource == null) {
                throw new RuntimeException("File %s not found".formatted(fullPath));
            }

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
