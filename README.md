# plant-node

A Java Swing application for simulating and visualizing the control response of a noisy, deterministic/non-linear plant.

## Features

- Adjustable real-time control signal
- Gaussian process and output noise
- Live temperature and pressure charting
- Temperature, pressure, and flow-rate metrics
- Maven-based build and JUnit tests

## Run

```shell
mvn clean package
java -jar target/plant-node-0.1.0-SNAPSHOT.jar
```

## Test

```shell
mvn test
```
