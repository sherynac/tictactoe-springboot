package com.svi.training.tictactoe.util;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FileUtil {

    private static final String DELIMITER = ",";
    private static final String MISSING_ID = "-";

    private FileUtil() {
    }

    public static void createDirectories(Path folder) {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create folder " + folder, e);
        }
    }

    public static List<String> readLines(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .filter(line -> !line.isBlank())
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    public static void writeLines(Path file, List<String> lines) {
        writeAtomically(file, tmp -> Files.write(tmp, lines, StandardCharsets.UTF_8));
    }

    private static void writeAtomically(Path file, FileWriter writer) {
        Path tmp = null;
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            tmp = Files.createTempFile(parent, "write-", ".tmp");
            writer.write(tmp);
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        } finally {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException e) {
                    throw new UncheckedIOException("Could not clean up " + tmp, e);
                }
            }
        }
    }

    @FunctionalInterface
    private interface FileWriter {
        void write(Path file) throws IOException;
    }

    public static void appendLine(Path file, String line) {
        List<String> lines = Files.exists(file) ? new ArrayList<>(readLines(file)) : new ArrayList<>();
        lines.add(line);
        writeLines(file, lines);
    }

    public static String readText(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }
    }

    public static void writeText(Path file, String text) {
        writeAtomically(file, tmp -> Files.writeString(tmp, text, StandardCharsets.UTF_8));
    }

    public static List<Path> listFiles(Path folder, String glob) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, glob)) {
            List<Path> files = new ArrayList<>();
            stream.forEach(files::add);
            return files;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not list files in " + folder, e);
        }
    }

    public static String formatRecord(List<String> values) {
        boolean invalid = values.stream()
                .anyMatch(value -> value.matches("(?s).*[,\"\\r\\n].*"));
        if (invalid) {
            throw new IllegalArgumentException("Record value contains a reserved character");
        }
        return String.join(DELIMITER, values);
    }

    public static List<String> parseRecord(String text) {
        return List.of(text.split(DELIMITER, -1));
    }

    public static String formatOptionalUuid(UUID id) {
        return id != null ? id.toString() : MISSING_ID;
    }

    public static UUID parseOptionalUuid(String value) {
        return MISSING_ID.equals(value) ? null : UUID.fromString(value);
    }
}
