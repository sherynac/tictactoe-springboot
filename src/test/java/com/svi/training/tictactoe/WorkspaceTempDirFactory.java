package com.svi.training.tictactoe;

import org.junit.jupiter.api.extension.AnnotatedElementContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.io.TempDirFactory;
import java.nio.file.Files;
import java.nio.file.Path;

public class WorkspaceTempDirFactory implements TempDirFactory {
    @Override
    public Path createTempDirectory(AnnotatedElementContext element, ExtensionContext context) throws Exception {
        Path parent = Path.of(System.getProperty("basedir", System.getProperty("user.dir")), "target", "test-records");
        Files.createDirectories(parent);
        return Files.createTempDirectory(parent, "case-");
    }
}
