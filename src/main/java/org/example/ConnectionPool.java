package org.example;

import java.util.Optional;

public class ConnectionPool {
    public static final int MAX_CAPACITY = 65_535;
    private final int capacity;

    public ConnectionPool(int capacity) {
        if (capacity <= 0 || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Capacity must be between 1 and " + MAX_CAPACITY + ": " + capacity);
        }
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableCount(){ return 0; }

    public int getInUseCount(){ return 0; }

    public int getTotalCount(){ return 0; }

    public Optional<Connection> requestConnection() {
        return Optional.of(new Connection(1));
    }
}
