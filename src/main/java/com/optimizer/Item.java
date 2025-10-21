package com.optimizer;

import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Represents the properties of an item that can be placed in the 2D space.
 * This record is immutable and holds all static data about an item type.
 */
public record Item(String name, ShapeType shape, double price, double width, double height) {

    /**
     * Enum to define the different shapes of items.
     */
    public enum ShapeType {
        RECTANGLE, SQUARE, CIRCLE, TRIANGLE
    }

    /**
     * Calculates the area of the item based on its shape.
     *
     * @return The calculated area.
     */
    public double getArea() {
        return switch (shape) {
            case RECTANGLE, SQUARE -> width * height;
            case CIRCLE -> Math.PI * Math.pow(width / 2, 2); // width is diameter
            case TRIANGLE -> 0.5 * width * height; // width is base
        };
    }

    /**
     * Creates a geometric Area object for collision detection and visualization.
     *
     * @param x The x-coordinate of the top-left corner.
     * @param y The y-coordinate of the top-left corner.
     * @return An Area object representing the item's shape at the given position.
     */
    public Area getGeometricArea(double x, double y) {
        return switch (shape) {
            case RECTANGLE, SQUARE -> new Area(new Rectangle2D.Double(x, y, width, height));
            case CIRCLE -> new Area(new Ellipse2D.Double(x, y, width, width)); // width is diameter
            case TRIANGLE -> {
                Path2D path = new Path2D.Double();
                path.moveTo(x, y + height);
                path.lineTo(x + (width / 2), y);
                path.lineTo(x + width, y + height);
                path.closePath();
                yield new Area(path);
            }
        };
    }
}