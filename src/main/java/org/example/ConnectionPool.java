package org.example;

public class ConnectionPool {
    private final int capacity;

    public ConnectionPool(int capacity) {
        if (capacity <= 0 || capacity > 65_535) {
            throw new IllegalArgumentException("Capacity must be between 1 and 65535: " + capacity);
        }
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }
}
