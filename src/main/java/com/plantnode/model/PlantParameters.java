package com.plantnode.model;

public record PlantParameters(
        double temperatureGain,
        double pressureGain,
        double flowGain,
        double temperatureTimeConstant,
        double pressureTimeConstant,
        double flowTimeConstant,
        double temperatureNoise,
        double pressureNoise,
        double flowNoise,
        double outputNoise,
        double minimumFlow
) {
    public PlantParameters {
        requirePositive("temperatureGain", temperatureGain);
        requirePositive("pressureGain", pressureGain);
        requirePositive("flowGain", flowGain);
        requirePositive("temperatureTimeConstant", temperatureTimeConstant);
        requirePositive("pressureTimeConstant", pressureTimeConstant);
        requirePositive("flowTimeConstant", flowTimeConstant);
        requireNonNegative("temperatureNoise", temperatureNoise);
        requireNonNegative("pressureNoise", pressureNoise);
        requireNonNegative("flowNoise", flowNoise);
        requireNonNegative("outputNoise", outputNoise);
        requireNonNegative("minimumFlow", minimumFlow);
    }

    public static PlantParameters nominal() {
        return new PlantParameters(
                0.48, 0.16, 0.0045,
                5.56, 2.22, 1.43,
                0.015, 0.020, 0.001, 0.03,
                0.0
        );
    }

    private static void requirePositive(String name, double value) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }

    private static void requireNonNegative(String name, double value) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + " must be non-negative");
        }
    }
}
