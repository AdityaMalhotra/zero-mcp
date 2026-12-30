package com.aditya.zeromcp.openapi;

import com.aditya.zeromcp.config.ZeroMcpProperties.App;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileSpecSourceTests {

    private final FileSpecSource source = new FileSpecSource();

    private static App app(Path spec) {
        return new App("hr", "http://localhost", spec.toString(), null);
    }

    @Test
    void readsTheFile(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("spec.json"), "from file");

        assertThat(source.read(app(file))).isEqualTo("from file");
    }

    @Test
    void failsWhenTheFileIsMissing(@TempDir Path dir) {
        assertThatThrownBy(() -> source.read(app(dir.resolve("missing.json"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing.json");
    }
}
