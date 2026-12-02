package org.example;

public class ConnectionPool {
    private final int capacity;

    public ConnectionPool(int capacity) {
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }
}
