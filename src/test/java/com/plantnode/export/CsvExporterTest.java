package com.plantnode.export;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.plantnode.PlantState;

class CsvExporterTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void exportsHeaderAndStates() throws Exception {
        Path destination = temporaryDirectory.resolve("history.csv");
        CsvExporter.export(List.of(new PlantState(1.0, 20.0, 31.6, 104.5, 0.34, 0.01)), destination);

        String content = Files.readString(destination);
        assertTrue(content.startsWith("time_seconds,control_signal,temperature_c"));
        assertTrue(content.contains("1.000000,20.000000,31.600000"));
    }
}
