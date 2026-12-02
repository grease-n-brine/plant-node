package com.plantnode;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.plantnode.export.CsvExporter;

public final class PlantNodeFrame extends JFrame {
    private final PlantSimulator simulator = new PlantSimulator();
    private final MetricHistory history = new MetricHistory(300);
    private final MetricChart chart = new MetricChart(history);
    private final JLabel temperatureValue = metricLabel("22.00 °C");
    private final JLabel pressureValue = metricLabel("101.30 kPa");
    private final JLabel flowValue = metricLabel("0.250");
    private final JLabel controlValue = new JLabel("0%", SwingConstants.RIGHT);
    private final JSlider controlSlider = new JSlider(0, 100, 0);
    private final JButton pauseButton = new JButton("Pause");
    private final JButton resetButton = new JButton("Reset");
    private final JButton exportButton = new JButton("Export CSV");
    private final Timer timer;

    public PlantNodeFrame() {
        super("Plant Node — Dynamics Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(760, 520));
        setLayout(new BorderLayout(12, 12));

        add(buildControlPanel(), BorderLayout.WEST);
        add(buildChartPanel(), BorderLayout.CENTER);

        timer = new Timer(100, event -> updateSimulation());
        timer.start();

        controlSlider.addChangeListener(event -> {
            double value = controlSlider.getValue();
            controlValue.setText(value + "%");
            simulator.setControlSignal(value);
        });
        pauseButton.addActionListener(event -> togglePause());
        resetButton.addActionListener(event -> resetSimulation());
        exportButton.addActionListener(event -> exportHistory());
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 16));
        panel.setPreferredSize(new Dimension(280, 600));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new java.awt.Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel title = new JLabel("Control Signal");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel sliderPanel = new JPanel(new BorderLayout(8, 8));
        controlValue.setFont(controlValue.getFont().deriveFont(Font.BOLD, 20f));
        sliderPanel.add(controlValue, BorderLayout.NORTH);
        controlSlider.setMajorTickSpacing(25);
        controlSlider.setMinorTickSpacing(5);
        controlSlider.setPaintTicks(true);
        controlSlider.setPaintLabels(true);
        sliderPanel.add(controlSlider, BorderLayout.CENTER);

        JPanel values = new JPanel(new GridLayout(3, 1, 8, 12));
        values.setBorder(BorderFactory.createTitledBorder("Internal Metrics"));
        values.add(metricRow("Temperature", temperatureValue));
        values.add(metricRow("Pressure", pressureValue));
        values.add(metricRow("Flow Rate", flowValue));

        JPanel top = new JPanel(new BorderLayout(8, 20));
        top.add(title, BorderLayout.NORTH);
        top.add(sliderPanel, BorderLayout.CENTER);
        top.add(values, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new GridLayout(3, 1, 6, 6));
        actions.add(pauseButton);
        actions.add(resetButton);
        actions.add(exportButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Live Plant Response");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 8, 12, 8));
        panel.add(title, BorderLayout.NORTH);
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }

    private JPanel metricRow(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        row.add(new JLabel(label), BorderLayout.WEST);
        row.add(value, BorderLayout.EAST);
        return row;
    }

    private static JLabel metricLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        return label;
    }

    private void togglePause() {
        if (timer.isRunning()) {
            timer.stop();
            pauseButton.setText("Resume");
        } else {
            timer.start();
            pauseButton.setText("Pause");
        }
    }

    private void resetSimulation() {
        controlSlider.setValue(0);
        simulator.reset();
        history.clear();
        temperatureValue.setText("22.00 °C");
        pressureValue.setText("101.30 kPa");
        flowValue.setText("0.250");
        chart.repaint();
    }

    private void exportHistory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("plant-node.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path destination = chooser.getSelectedFile().toPath();
        try {
            CsvExporter.export(history.snapshot(), destination);
            JOptionPane.showMessageDialog(this, "Simulation data exported.",
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSimulation() {
        PlantState state = simulator.step(0.1);
        history.add(state);
        temperatureValue.setText(String.format("%.2f °C", state.temperatureC()));
        pressureValue.setText(String.format("%.2f kPa", state.pressureKpa()));
        flowValue.setText(String.format("%.3f", state.flowRate()));
        chart.repaint();
    }
}
