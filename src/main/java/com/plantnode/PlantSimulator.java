package com.plantnode;

import java.util.Random;

import com.plantnode.model.PlantParameters;

public final class PlantSimulator {
    private final Random random;
    private final PlantParameters parameters;
    private double timeSeconds;
    private double controlSignal;
    private double temperatureC;
    private double pressureKpa;
    private double flowRate;

    public PlantSimulator(Random random, PlantParameters parameters) {
        if (random == null) {
            throw new IllegalArgumentException("random must not be null");
        }
        if (parameters == null) {
            throw new IllegalArgumentException("parameters must not be null");
        }
        this.random = random;
        this.parameters = parameters;
        reset();
    }

    public PlantSimulator(Random random) {
        this(random, PlantParameters.nominal());
    }

    public PlantSimulator() {
        this(new Random(), PlantParameters.nominal());
    }

    public synchronized void setControlSignal(double controlSignal) {
        if (!Double.isFinite(controlSignal)) {
            throw new IllegalArgumentException("control signal must be finite");
        }
        this.controlSignal = clamp(controlSignal, 0.0, 100.0);
    }

    public synchronized double getControlSignal() {
        return controlSignal;
    }

    public synchronized PlantState step(double dtSeconds) {
        if (!Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
            throw new IllegalArgumentException("time step must be positive and finite");
        }

        timeSeconds += dtSeconds;

        double temperatureTarget = 22.0 + parameters.temperatureGain() * controlSignal;
        double pressureTarget = 101.3 + parameters.pressureGain() * controlSignal;
        double flowTarget = 0.25 + parameters.flowGain() * controlSignal;

        temperatureC += (temperatureTarget - temperatureC)
                * firstOrderResponse(parameters.temperatureTimeConstant(), dtSeconds);
        pressureKpa += (pressureTarget - pressureKpa)
                * firstOrderResponse(parameters.pressureTimeConstant(), dtSeconds);
        flowRate += (flowTarget - flowRate)
                * firstOrderResponse(parameters.flowTimeConstant(), dtSeconds);

        temperatureC += random.nextGaussian() * parameters.temperatureNoise() * Math.sqrt(dtSeconds);
        pressureKpa += random.nextGaussian() * parameters.pressureNoise() * Math.sqrt(dtSeconds);
        flowRate += random.nextGaussian() * parameters.flowNoise() * Math.sqrt(dtSeconds);

        flowRate = clamp(flowRate, parameters.minimumFlow(), Double.MAX_VALUE);
        double outputNoise = random.nextGaussian() * parameters.outputNoise();
        return new PlantState(timeSeconds, controlSignal,
                temperatureC, pressureKpa, flowRate, outputNoise);
    }

    public synchronized void reset() {
        timeSeconds = 0.0;
        controlSignal = 0.0;
        temperatureC = 22.0;
        pressureKpa = 101.3;
        flowRate = 0.25;
    }

    private static double firstOrderResponse(double timeConstant, double dtSeconds) {
        return 1.0 - Math.exp(-dtSeconds / timeConstant);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
