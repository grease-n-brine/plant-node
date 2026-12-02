package com.plantnode;

import java.util.Random;

public final class PlantSimulator {
    private final Random random;
    private double timeSeconds;
    private double controlSignal;
    private double temperatureC;
    private double pressureKpa;
    private double flowRate;

    public PlantSimulator(Random random) {
        this.random = random;
        temperatureC = 22.0;
        pressureKpa = 101.3;
        flowRate = 0.25;
    }

    public PlantSimulator() {
        this(new Random());
    }

    public synchronized void setControlSignal(double controlSignal) {
        this.controlSignal = clamp(controlSignal, 0.0, 100.0);
    }

    public synchronized double getControlSignal() {
        return controlSignal;
    }

    public synchronized PlantState step(double dtSeconds) {
        timeSeconds += dtSeconds;

        double temperatureTarget = 22.0 + 0.48 * controlSignal;
        double pressureTarget = 101.3 + 0.16 * controlSignal;
        double flowTarget = 0.25 + 0.0045 * controlSignal;

        temperatureC += (temperatureTarget - temperatureC) * (1.0 - Math.exp(-0.18 * dtSeconds));
        pressureKpa += (pressureTarget - pressureKpa) * (1.0 - Math.exp(-0.45 * dtSeconds));
        flowRate += (flowTarget - flowRate) * (1.0 - Math.exp(-0.7 * dtSeconds));

        temperatureC += random.nextGaussian() * 0.015 * dtSeconds;
        pressureKpa += random.nextGaussian() * 0.020 * dtSeconds;
        flowRate += random.nextGaussian() * 0.001 * dtSeconds;

        double outputNoise = random.nextGaussian() * 0.03;
        return new PlantState(timeSeconds, controlSignal,
                temperatureC, pressureKpa, clamp(flowRate, 0.0, Double.MAX_VALUE), outputNoise);
    }

    public synchronized void reset() {
        timeSeconds = 0.0;
        controlSignal = 0.0;
        temperatureC = 22.0;
        pressureKpa = 101.3;
        flowRate = 0.25;
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
