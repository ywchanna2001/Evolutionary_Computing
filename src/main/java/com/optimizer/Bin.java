package com.optimizer;

import java.awt.geom.Rectangle2D;

/**
 * Represents a bin (a rectangular subdivision) within the main 2D space.
 */
public record Bin(String name, double x, double y, double width, double height) {

    /**
     * Checks if a given PlacedItem is fully contained within this bin.
     *
     * @param pItem The item to check.
     * @return true if the item is within bounds, false otherwise.
     */
    public boolean contains(PlacedItem pItem) {
        Item item = pItem.getItem();
        return pItem.getX() >= x &&
                pItem.getY() >= y &&
                (pItem.getX() + item.width()) <= (x + width) &&
                (pItem.getY() + item.height()) <= (y + height);
    }

    public Rectangle2D.Double getShape() {
        return new Rectangle2D.Double(x, y, width, height);
    }

    public double getArea() {
        return width * height;
    }
}
