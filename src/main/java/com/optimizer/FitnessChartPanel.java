package com.optimizer;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

/**
 * A JPanel that visualizes the Best Fitness and Average Fitness over generations as a line chart.
 */
public class FitnessChartPanel extends JPanel {

    private static final int PADDING = 30;
    private static final int LABEL_PADDING = 25;
    private static final Color BEST_FITNESS_COLOR = new Color(0, 102, 204);
    private static final Color AVG_FITNESS_COLOR = new Color(204, 0, 0);
    private static final Stroke GRAPH_STROKE = new BasicStroke(2f);

    private final List<Double> bestFitnessHistory;
    private final List<Double> avgFitnessHistory;

    public FitnessChartPanel(List<Double> bestFitnessHistory, List<Double> avgFitnessHistory) {
        this.bestFitnessHistory = bestFitnessHistory;
        this.avgFitnessHistory = avgFitnessHistory;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (bestFitnessHistory == null || bestFitnessHistory.isEmpty()) {
            return;
        }

        double maxFitness = Collections.max(bestFitnessHistory);
        double minFitness = 0; // Assuming fitness doesn't go below zero

        double xScale = ((double) getWidth() - 2 * PADDING - LABEL_PADDING) / (bestFitnessHistory.size() - 1);
        double yScale = ((double) getHeight() - 2 * PADDING - LABEL_PADDING) / (maxFitness - minFitness);

        // Draw white background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(PADDING + LABEL_PADDING, PADDING, getWidth() - (2 * PADDING) - LABEL_PADDING, getHeight() - 2 * PADDING - LABEL_PADDING);
        g2d.setColor(Color.BLACK);

        // Draw Y-axis
        g2d.drawLine(PADDING + LABEL_PADDING, getHeight() - PADDING - LABEL_PADDING, PADDING + LABEL_PADDING, PADDING);
        // Draw X-axis
        g2d.drawLine(PADDING + LABEL_PADDING, getHeight() - PADDING - LABEL_PADDING, getWidth() - PADDING, getHeight() - PADDING - LABEL_PADDING);

        // Draw labels and ticks for Y-axis
        for (int i = 0; i < 5; i++) {
            int y = getHeight() - PADDING - LABEL_PADDING - (i * (getHeight() - 2 * PADDING - LABEL_PADDING) / 4);
            g2d.drawLine(PADDING + LABEL_PADDING - 5, y, PADDING + LABEL_PADDING, y);
            String label = String.format("%.0f", minFitness + (maxFitness - minFitness) * i / 4.0);
            g2d.drawString(label, PADDING, y);
        }

        // Draw the graph lines
        drawGraphLine(g2d, bestFitnessHistory, BEST_FITNESS_COLOR, xScale, yScale, maxFitness);
        drawGraphLine(g2d, avgFitnessHistory, AVG_FITNESS_COLOR, xScale, yScale, maxFitness);

        // Draw Legend
        g2d.setColor(BEST_FITNESS_COLOR);
        g2d.fillRect(getWidth() - 120, 20, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Best Fitness", getWidth() - 105, 30);

        g2d.setColor(AVG_FITNESS_COLOR);
        g2d.fillRect(getWidth() - 120, 40, 10, 10);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Avg Fitness", getWidth() - 105, 50);
    }

    private void drawGraphLine(Graphics2D g2d, List<Double> data, Color color, double xScale, double yScale, double maxFitness) {
        g2d.setColor(color);
        g2d.setStroke(GRAPH_STROKE);

        for (int i = 0; i < data.size() - 1; i++) {
            int x1 = (int) (i * xScale + PADDING + LABEL_PADDING);
            int y1 = (int) ((maxFitness - data.get(i)) * yScale + PADDING);
            int x2 = (int) ((i + 1) * xScale + PADDING + LABEL_PADDING);
            int y2 = (int) ((maxFitness - data.get(i + 1)) * yScale + PADDING);
            g2d.drawLine(x1, y1, x2, y2);
        }
    }
}