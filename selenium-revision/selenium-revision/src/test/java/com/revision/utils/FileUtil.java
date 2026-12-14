package com.revision.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.stream.Stream;

public final class FileUtil {
    private FileUtil() {}

    public static void cleanDir(Path dir) throws IOException {
        Files.createDirectories(dir);
        try (Stream<Path> s = Files.list(dir)) {
            for (Path p : (Iterable<Path>) s::iterator) {
                if (Files.isRegularFile(p)) Files.delete(p);
            }
        }
    }

    /** Replaces Thread.sleep(10000) from the video: polls until a finished download shows up. */
    public static Path waitForDownload(Path dir, Duration timeout) throws IOException, InterruptedException {
        long end = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < end) {
            try (Stream<Path> s = Files.list(dir)) {
                Optional<Path> done = s.filter(Files::isRegularFile)
                        .filter(p -> {
                            String n = p.getFileName().toString();
                            return !n.endsWith(".crdownload") && !n.endsWith(".part") && !n.endsWith(".tmp");
                        })
                        .filter(p -> p.toFile().length() > 0)
                        .findFirst();
                if (done.isPresent()) return done.get();
            }
            Thread.sleep(300);
        }
        throw new AssertionError("No finished download in " + dir + " after " + timeout);
    }
}
