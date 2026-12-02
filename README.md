# plant-node

Plant Node is a Java Swing application for observing noisy plant dynamics in real time. It provides a configurable control signal and presents temperature, pressure, and flow response while the simulation is running.

## Features

- Real-time first-order plant response
- Adjustable control signal from 0 to 100 percent
- Gaussian process noise and measurement noise
- Live temperature, pressure, and flow chart
- Pause, resume, reset, and CSV export controls
- Configurable plant gains and time constants
- Maven build and JUnit test coverage

## Architecture

- `com.plantnode.PlantSimulator` advances the plant state
- `com.plantnode.model.PlantParameters` defines gains, time constants, and noise levels
- `com.plantnode.MetricHistory` retains recent simulation samples
- `com.plantnode.PlantNodeFrame` provides the Swing interface
- `com.plantnode.MetricChart` renders the live response
- `com.plantnode.export.CsvExporter` writes recorded states to CSV

## Run

```shell
mvn clean package
java -jar target/plant-node-0.1.0-SNAPSHOT.jar
```

## Test

```shell
mvn test
```

## Export

The Export CSV button writes the buffered simulation history to a selected file. The export includes time, control signal, temperature, pressure, flow rate, and output noise for each recorded sample.
