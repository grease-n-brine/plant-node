package com.plantnode.export;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.plantnode.PlantState;

public final class CsvExporter {
    private CsvExporter() {
    }

    public static void export(List<PlantState> states, Path destination) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
            writer.write("time_seconds,control_signal,temperature_c,pressure_kpa,flow_rate,output_noise");
            writer.newLine();
            for (PlantState state : states) {
                writer.write(String.format(Locale.US,
                        "%.6f,%.6f,%.6f,%.6f,%.6f,%.6f",
                        state.timeSeconds(), state.controlSignal(), state.temperatureC(),
                        state.pressureKpa(), state.flowRate(), state.outputNoise()));
                writer.newLine();
            }
        }
    }
}
