package com.plantnode;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

public final class MetricChart extends JPanel {
    private final MetricHistory history;
    private final MetricSeries temperature;
    private final MetricSeries pressure;

    public MetricChart(MetricHistory history) {
        this.history = history;
        temperature = new MetricSeries("Temperature", Color.RED, PlantState::temperatureC);
        pressure = new MetricSeries("Pressure", Color.BLUE, PlantState::pressureKpa);
        setBackground(new Color(248, 250, 252));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 60;
        int right = getWidth() - 20;
        int top = 28;
        int bottom = getHeight() - 42;

        g.setColor(new Color(203, 213, 225));
        g.drawRect(left, top, right - left, bottom - top);

        g.setColor(new Color(148, 163, 184));
        g.setFont(g.getFont().deriveFont(Font.BOLD, 12f));
        g.drawString("Temperature (°C)", left, top - 10);
        g.setStroke(new BasicStroke(1.5f));
        drawNormalizedSeries(g, temperature, left, top, right, bottom);

        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{7f, 5f}, 0f));
        drawNormalizedSeries(g, pressure, left, top, right, bottom);

        g.setStroke(new BasicStroke(1f));
        g.setColor(Color.DARK_GRAY);
        g.drawString("Temperature", left, getHeight() - 20);
        g.setColor(Color.RED);
        g.fillRect(left + 100, getHeight() - 29, 18, 3);
        g.setColor(Color.DARK_GRAY);
        g.drawString("Pressure", left + 130, getHeight() - 20);
        g.setColor(Color.BLUE);
        g.fillRect(left + 190, getHeight() - 29, 18, 3);
        g.dispose();
    }

    private void drawNormalizedSeries(Graphics2D g, MetricSeries series,
                                      int left, int top, int right, int bottom) {
        List<PlantState> states = history.snapshot();
        if (states.isEmpty()) {
            return;
        }

        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;
        for (PlantState state : states) {
            double value = series.evaluator().applyAsDouble(state);
            minimum = Math.min(minimum, value);
            maximum = Math.max(maximum, value);
        }
        if (maximum - minimum < 0.001) {
            minimum -= 1.0;
            maximum += 1.0;
        }

        int previousX = left;
        int previousY = bottom;
        g.setColor(series.color());
        for (int i = 0; i < states.size(); i++) {
            double value = series.evaluator().applyAsDouble(states.get(i));
            int x = left + (int) ((right - left) * i / (double) Math.max(1, states.size() - 1));
            int y = bottom - (int) ((bottom - top) * ((value - minimum) / (maximum - minimum)));
            if (i > 0) {
                g.drawLine(previousX, previousY, x, y);
            }
            previousX = x;
            previousY = y;
        }
    }

    private record MetricSeries(
            String label,
            Color color,
            java.util.function.ToDoubleFunction<PlantState> evaluator
    ) {
    }
}
