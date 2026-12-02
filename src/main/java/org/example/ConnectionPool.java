package org.example;

import java.util.*;

/**
 * A fixed-capacity pool of reusable connections.
 *
 * <p>Each connection is either <em>available</em> (idle, ready for reuse) or
 * <em>in use</em> (held by a client). The pool never manages more than
 * {@link #getCapacity()} connections in total, counting both states.
 *
 * <p>Design notes:
 * <ul>
 *   <li>Available connections are held in a {@link Deque}. The most recently
 *       released connection is reused first.</li>
 *   <li>In-use connections are held in a {@link Set}, giving fast membership
 *       checks when a connection is released.</li>
 *   <li>Connections are compared by identity, so a connection created
 *       elsewhere is never mistaken for one of this pool's, even if the ids match.</li>
 *   <li>A new connection is only created when no connection is available, so
 *       the number in use always equals the number created at that moment.</li>
 * </ul>
 *
 * <p>This class is not thread-safe.
 */
public class ConnectionPool {
    /** The largest permitted capacity (the specification requires less than 65,536). */
    public static final int MAX_CAPACITY = 65_535;

    /** The maximum number of connections this pool may manage. */
    private final int capacity;

    /** Connections currently held by clients. */
    private final Set<Connection> inUse = new HashSet<>();

    /** Historical count of requests served, including reuses. */
    private int totalCount;

    /** Idle connections ready for reuse (most recently released first). */
    private final Deque<Connection> available = new ArrayDeque<>();

    /**
     * Creates an empty pool.
     * @param capacity the maximum number of connections, from 1 to {@link #MAX_CAPACITY}
     * @throws IllegalArgumentException if {@code capacity} is outside that range
     */
    public ConnectionPool(int capacity) {
        if (capacity <= 0 || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Capacity must be between 1 and " + MAX_CAPACITY + ": " + capacity);
        }
        this.capacity = capacity;
    }

    /**
     * Requests a connection.
     * <p>If an available connection exists it is reused. Otherwise a new one is
     * created, provided the capacity has not been reached. The returned
     * connection becomes in use and the total count increases by one.
     * @return the connection, or {@link Optional#empty()} if every connection
     *         is in use and the capacity has been reached
     */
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

    /**
     * Returns an in-use connection to the pool, making it available for reuse.
     * @param connection the connection to release
     * @throws IllegalArgumentException if {@code connection} is {@code null}
     *         or was not created by this pool
     * @throws IllegalStateException if {@code connection} has already been released
     */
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

    /** @return the maximum number of connections this pool can manage */
    public int getCapacity() { return capacity; }

    /** @return the number of idle connections ready for reuse */
    public int getAvailableCount(){ return available.size(); }

    /** @return the number of connections currently held by clients */
    public int getInUseCount(){ return inUse.size(); }

    /**
     * @return the historical total of requests served, including reused
     *         connections (not only distinct connections created)
     */
    public int getTotalCount(){ return totalCount; }

}
