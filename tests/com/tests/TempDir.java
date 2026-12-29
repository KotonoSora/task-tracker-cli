package com.tests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

final class TempDir implements AutoCloseable {

    private final Path path;

    private TempDir(Path path) {
        this.path = path;
    }

    static TempDir create() throws IOException {
        return new TempDir(Files.createTempDirectory("task-tracker-test-"));
    }

    Path path() {
        return path;
    }

    @Override
    public void close() {
        try {
            if (!Files.exists(path)) {
                return;
            }

            try (Stream<Path> paths = Files.walk(path)) {
                paths.sorted(Comparator.reverseOrder()).forEach(item -> {
                    try {
                        Files.deleteIfExists(item);
                    } catch (IOException exception) {
                        throw new UncheckedIOException(exception);
                    }
                });
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
