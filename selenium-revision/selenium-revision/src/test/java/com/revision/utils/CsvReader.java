package com.revision.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public final class CsvReader {
    private CsvReader() {}

    /** Reads a simple comma separated file (first line = header) into a TestNG DataProvider array. */
    public static Object[][] read(String file) {
        try {
            List<String> lines = Files.readAllLines(Path.of(file)).stream()
                    .map(String::trim)
                    .filter(l -> !l.isEmpty())
                    .collect(Collectors.toList());
            return lines.stream().skip(1).map(l -> (Object[]) l.split(",", -1)).toArray(Object[][]::new);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }
}
