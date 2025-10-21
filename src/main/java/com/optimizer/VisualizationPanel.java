package com.optimizer;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.util.List;

/**
 * A Java Swing component to visualize the final arrangement of items in the 2D space.
 */
public class VisualizationPanel extends JPanel {

    private final List<PlacedItem> arrangement;
    private final List<Bin> bins;
    private final int panelWidth;
    private final int panelHeight;
    private final double scaleX;
    private final double scaleY;

    public VisualizationPanel(List<PlacedItem> arrangement, List<Bin> bins, int totalWidth, int totalHeight) {
        this.arrangement = arrangement;
        this.bins = bins;
        this.panelWidth = 500; // Fixed panel size
        this.panelHeight = 500;
        this.scaleX = (double) panelWidth / totalWidth;
        this.scaleY = (double) panelHeight / totalHeight;
        setPreferredSize(new Dimension(panelWidth, panelHeight + 40)); // Add some padding
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smoother shapes
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw Bins
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(new Color(220, 220, 220)); // Light gray for bins
        for (Bin bin : bins) {
            int x = (int) (bin.x() * scaleX);
            int y = (int) (bin.y() * scaleY);
            int w = (int) (bin.width() * scaleX);
            int h = (int) (bin.height() * scaleY);
            g2d.fillRect(x, y, w, h);
        }

        // Draw Bin Outlines and Labels
        g2d.setColor(Color.GRAY);
        for (Bin bin : bins) {
            int x = (int) (bin.x() * scaleX);
            int y = (int) (bin.y() * scaleY);
            int w = (int) (bin.width() * scaleX);
            int h = (int) (bin.height() * scaleY);
            g2d.drawRect(x, y, w, h);
            g2d.setColor(Color.BLACK);
            g2d.drawString(bin.name(), x + 5, y + 15);
            g2d.setColor(Color.GRAY);
        }

        // Draw Items
        for (PlacedItem pItem : arrangement) {
            Item item = pItem.getItem();
            int x = (int) (pItem.getX() * scaleX);
            int y = (int) (pItem.getY() * scaleY);

            // Get the scaled geometric shape
            Shape shape = pItem.getItem()
                    .getGeometricArea(pItem.getX(), pItem.getY())
                    .createTransformedArea(java.awt.geom.AffineTransform.getScaleInstance(scaleX, scaleY));

            // Set color based on item type
            g2d.setColor(getItemColor(item.name()));
            g2d.fill(shape);

            // Draw a black outline
            g2d.setColor(Color.BLACK);
            g2d.draw(shape);
        }
    }

    private Color getItemColor(String itemName) {
        return switch (itemName) {
            case "A" -> new Color(135, 206, 250, 180); // Light Sky Blue
            case "B" -> new Color(255, 160, 122, 180); // Light Salmon
            case "C" -> new Color(144, 238, 144, 180); // Light Green
            case "D" -> new Color(255, 228, 181, 180); // Moccasin
            default -> new Color(211, 211, 211, 180); // Light Gray
        };
    }
}
