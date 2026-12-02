package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * State-based unit tests for {@link ConnectionPool}, written test-first (TDD).
 * <p>Every test checks only observable state through the pool's public API
 * (counts, returned values, thrown exceptions). No mocks or stubs are used.
 * <p>Test groups:
 * <ul>
 *   <li>Construction: capacity reporting, validation and boundaries</li>
 *   <li>Initial state: a new pool is empty</li>
 *   <li>Requesting: returning connections, updating counts, enforcing capacity</li>
 *   <li>Releasing: making connections available, rejecting invalid releases</li>
 *   <li>Reuse: released connections are reused and capacity is never exceeded</li>
 * </ul>
 */
class ConnectionPoolTest {
    /** The capacity passed to the constructor is the capacity the pool reports. */
    @Test
    void reportsCapacityItWasCreatedWith() {
        /**
         * Capacities outside 1..65535 are rejected with {@link IllegalArgumentException}.
         * Covers zero, negative, one above the maximum, and the int extremes.
         */
        ConnectionPool pool = new ConnectionPool(5);
        assertEquals(5, pool.getCapacity());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 65536, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void rejectsInvalidCapacity(int capacity) {
        assertThrows(IllegalArgumentException.class, () -> new ConnectionPool(capacity));
    }

    /** The lowest (1) and highest (65535) valid capacities are accepted. */
    @ParameterizedTest
    @ValueSource(ints = {1, ConnectionPool.MAX_CAPACITY})
    void acceptsBoundaryCapacities(int capacity) {
        assertEquals(capacity, new ConnectionPool(capacity).getCapacity());
    }

    /** A newly created pool has zero available, in-use and total connections. */
    @Test
    void newPoolHasNoConnections() {
        ConnectionPool pool = new ConnectionPool(3);
        assertEquals(0, pool.getAvailableCount());
        assertEquals(0, pool.getInUseCount());
        assertEquals(0, pool.getTotalCount());
    }

    /** Requesting from a pool with free capacity returns a present connection. */
    @Test
    void requestReturnsAConnection() {
        ConnectionPool pool = new ConnectionPool(2);
        assertTrue(pool.requestConnection().isPresent());
    }

    /**
     * After one request: in-use is 1, available is 0 and total is 1.
     */
    @Test
    void requestMarksConnectionInUse() {
        ConnectionPool pool = new ConnectionPool(2);
        pool.requestConnection();
        assertEquals(1, pool.getInUseCount());
        assertEquals(0, pool.getAvailableCount());
        assertEquals(1, pool.getTotalCount());
    }

    /**
     * Two successive requests return distinct connection objects with distinct
     * ids, and both are counted as in use.
     */
    @Test
    void successiveRequestsReturnDifferentConnections() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection first = pool.requestConnection().orElseThrow();
        Connection second = pool.requestConnection().orElseThrow();
        assertNotSame(first, second);
        assertEquals(2, pool.getInUseCount());
        assertNotEquals(first.getId(), second.getId());
    }

    /**
     * When every connection is in use, a further request returns an empty
     * {@code Optional}. Counts are unchanged by the failed request.
     */
    @Test
    void requestFailsWhenCapacityIsReached() {
        ConnectionPool pool = new ConnectionPool(2);
        pool.requestConnection();
        pool.requestConnection();

        assertTrue(pool.requestConnection().isEmpty());
        assertEquals(2, pool.getInUseCount());
        assertEquals(2, pool.getTotalCount());
    }

    /** Releasing an in-use connection moves it from in-use to available. */
    @Test
    void releasedConnectionBecomesAvailable() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection c = pool.requestConnection().orElseThrow();

        pool.releaseConnection(c);

        assertEquals(0, pool.getInUseCount());
        assertEquals(1, pool.getAvailableCount());
    }

    /** Releasing {@code null} throws {@link IllegalArgumentException}. */
    @Test
    void releasingNullIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        assertThrows(IllegalArgumentException.class, () -> pool.releaseConnection(null));
    }

    /**
     * Releasing the same connection twice throws {@link IllegalStateException}
     * and does not add a duplicate to the available connections.
     */
    @Test
    void releasingTwiceIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection c = pool.requestConnection().orElseThrow();
        pool.releaseConnection(c);

        assertThrows(IllegalStateException.class, () -> pool.releaseConnection(c));
        assertEquals(1, pool.getAvailableCount());
    }

    /**
     * Releasing a connection that was not created by this pool throws
     * {@link IllegalArgumentException} and leaves the pool unchanged.
     */
    @Test
    void releasingForeignConnectionIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection foreign = new Connection(99);

        assertThrows(IllegalArgumentException.class, () -> pool.releaseConnection(foreign));
        assertEquals(0, pool.getAvailableCount());
    }

    /**
     * A released connection is handed out again (same object) instead of a new
     * one being created. A reuse still counts towards the total.
     */
    @Test
    void releasedConnectionIsReusedBeforeCreatingNewOne() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection first = pool.requestConnection().orElseThrow();
        pool.releaseConnection(first);

        Connection again = pool.requestConnection().orElseThrow();

        assertSame(first, again);
        assertEquals(1, pool.getInUseCount());
        assertEquals(0, pool.getAvailableCount());
        assertEquals(2, pool.getTotalCount());
    }

    /**
     * Idle connections count towards capacity. After releasing and
     * re-requesting every connection, the pool is exhausted and no extra
     * connection is created.
     */
    @Test
    void neverCreatesMoreConnectionsThanCapacity() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection a = pool.requestConnection().orElseThrow();
        Connection b = pool.requestConnection().orElseThrow();
        pool.releaseConnection(a);
        pool.releaseConnection(b);

        pool.requestConnection();
        pool.requestConnection();

        assertTrue(pool.requestConnection().isEmpty());
        assertEquals(2, pool.getInUseCount());
        assertEquals(0, pool.getAvailableCount());
    }
}
