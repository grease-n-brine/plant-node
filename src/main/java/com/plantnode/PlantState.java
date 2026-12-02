package com.plantnode;

public record PlantState(
        double timeSeconds,
        double controlSignal,
        double temperatureC,
        double pressureKpa,
        double flowRate,
        double outputNoise
) {
}
