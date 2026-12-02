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

    public MetricChart(MetricHistory history) {
        this.history = history;
        setBackground(new Color(248, 250, 252));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 58;
        int right = getWidth() - 24;
        int top = 32;
        int bottom = getHeight() - 48;

        g.setColor(new Color(226, 232, 240));
        for (int i = 0; i <= 5; i++) {
            int y = top + (bottom - top) * i / 5;
            g.drawLine(left, y, right, y);
        }
        for (int i = 0; i <= 6; i++) {
            int x = left + (right - left) * i / 6;
            g.drawLine(x, top, x, bottom);
        }

        g.setColor(new Color(71, 85, 105));
        g.drawRect(left, top, right - left, bottom - top);

        drawSeries(g, "Temperature", Color.RED, left, top, right, bottom,
                PlantState::temperatureC);
        drawSeries(g, "Pressure", new Color(37, 99, 235), left, top, right, bottom,
                PlantState::pressureKpa);
        drawSeries(g, "Flow", new Color(22, 163, 74), left, top, right, bottom,
                PlantState::flowRate);

        drawLegend(g, left, getHeight() - 22);
        g.dispose();
    }

    private void drawSeries(Graphics2D g, String label, Color color,
                            int left, int top, int right, int bottom,
                            java.util.function.ToDoubleFunction<PlantState> evaluator) {
        List<PlantState> states = history.snapshot();
        if (states.size() < 2) {
            return;
        }

        double minimum = Double.POSITIVE_INFINITY;
        double maximum = Double.NEGATIVE_INFINITY;
        for (PlantState state : states) {
            double value = evaluator.applyAsDouble(state);
            minimum = Math.min(minimum, value);
            maximum = Math.max(maximum, value);
        }

        if (maximum - minimum < 0.001) {
            minimum -= 1.0;
            maximum += 1.0;
        }

        g.setColor(color);
        g.setStroke(new BasicStroke(label.equals("Pressure") ? 1.8f : 2.0f));
        int previousX = left;
        int previousY = bottom;
        for (int i = 0; i < states.size(); i++) {
            double value = evaluator.applyAsDouble(states.get(i));
            int x = left + (int) ((right - left) * i / (double) (states.size() - 1));
            int y = bottom - (int) ((bottom - top)
                    * ((value - minimum) / (maximum - minimum)));
            if (i > 0) {
                g.drawLine(previousX, previousY, x, y);
            }
            previousX = x;
            previousY = y;
        }
    }

    private void drawLegend(Graphics2D g, int left, int y) {
        g.setFont(g.getFont().deriveFont(Font.BOLD, 12f));
        int x = left;
        x = drawLegendItem(g, x, y, Color.RED, "Temperature");
        x = drawLegendItem(g, x, y, new Color(37, 99, 235), "Pressure");
        drawLegendItem(g, x, y, new Color(22, 163, 74), "Flow");

        g.setColor(new Color(100, 116, 139));
        g.drawString("Time", getWidth() - 58, getHeight() - 22);
    }

    private int drawLegendItem(Graphics2D g, int x, int y, Color color, String label) {
        g.setColor(color);
        g.fillRect(x, y - 8, 18, 3);
        g.setColor(new Color(51, 65, 85));
        g.drawString(label, x + 23, y);
        return x + 130;
    }
}
