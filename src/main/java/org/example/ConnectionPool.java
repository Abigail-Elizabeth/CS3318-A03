package org.example;

import java.util.*;

public class ConnectionPool {
    public static final int MAX_CAPACITY = 65_535;
    private final int capacity;
    private final Set<Connection> inUse = new HashSet<>();
    private int totalCount;
    private final Deque<Connection> available = new ArrayDeque<>();

    public ConnectionPool(int capacity) {
        if (capacity <= 0 || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Capacity must be between 1 and " + MAX_CAPACITY + ": " + capacity);
        }
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableCount(){ return available.size(); }

    public int getInUseCount(){ return inUse.size(); }

    public int getTotalCount(){ return totalCount; }

    public Optional<Connection> requestConnection() {
        Connection connection = available.pollFirst();
        if (connection == null) {
            if (inUse.size() >= capacity) {
                return Optional.empty();
            }
            connection = new Connection(inUse.size() + 1);
        }
        inUse.add(connection);
        totalCount++;
        return Optional.of(connection);
    }

    public void releaseConnection(Connection connection) {
        if (connection == null) throw new IllegalArgumentException("Connection must not be null");
        if (inUse.remove(connection)) {
            available.addFirst(connection);
        } else if (available.contains(connection)) {
            throw new IllegalStateException("Connection already released");
        } else {
            throw new IllegalArgumentException("Connection does not belong to this pool");
        }
    }
}
