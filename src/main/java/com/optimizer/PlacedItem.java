package com.optimizer;

/**
 * Represents an individual item placed at a specific location within the 2D space.
 * This class is the "Gene" of our Genetic Algorithm.
 */
public class PlacedItem {
    private final Item item;
    private double x;
    private double y;
    private boolean enabled; // A flag to determine if the item is included in the solution

    public PlacedItem(Item item, double x, double y, boolean enabled) {
        this.item = item;
        this.x = x;
        this.y = y;
        this.enabled = enabled;
    }

    // Copy constructor for immutability in GA operations
    public PlacedItem(PlacedItem other) {
        this.item = other.item;
        this.x = other.x;
        this.y = other.y;
        this.enabled = other.enabled;
    }

    // Getters
    public Item getItem() { return item; }
    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isEnabled() { return enabled; }

    @Override
    public String toString() {
        return String.format("%s at (%.1f, %.1f) - %s", item.name(), x, y, enabled ? "Enabled" : "Disabled");
    }
}