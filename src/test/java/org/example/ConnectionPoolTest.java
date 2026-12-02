package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;


class ConnectionPoolTest {
    @Test
    void reportsCapacityItWasCreatedWith() {
        ConnectionPool pool = new ConnectionPool(5);
        assertEquals(5, pool.getCapacity());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 65536, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void rejectsInvalidCapacity(int capacity) {
        assertThrows(IllegalArgumentException.class, () -> new ConnectionPool(capacity));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, ConnectionPool.MAX_CAPACITY})
    void acceptsBoundaryCapacities(int capacity) {
        assertEquals(capacity, new ConnectionPool(capacity).getCapacity());
    }

    @Test
    void newPoolHasNoConnections() {
        ConnectionPool pool = new ConnectionPool(3);
        assertEquals(0, pool.getAvailableCount());
        assertEquals(0, pool.getInUseCount());
        assertEquals(0, pool.getTotalCount());
    }

    @Test
    void requestReturnsAConnection() {
        ConnectionPool pool = new ConnectionPool(2);
        assertTrue(pool.requestConnection().isPresent());
    }

    @Test
    void requestMarksConnectionInUse() {
        ConnectionPool pool = new ConnectionPool(2);
        pool.requestConnection();
        assertEquals(1, pool.getInUseCount());
        assertEquals(0, pool.getAvailableCount());
        assertEquals(1, pool.getTotalCount());
    }

    @Test
    void successiveRequestsReturnDifferentConnections() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection first = pool.requestConnection().orElseThrow();
        Connection second = pool.requestConnection().orElseThrow();
        assertNotSame(first, second);
        assertEquals(2, pool.getInUseCount());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void requestFailsWhenCapacityIsReached() {
        ConnectionPool pool = new ConnectionPool(2);
        pool.requestConnection();
        pool.requestConnection();

        assertTrue(pool.requestConnection().isEmpty());
        assertEquals(2, pool.getInUseCount());
        assertEquals(2, pool.getTotalCount());
    }

    @Test
    void releasedConnectionBecomesAvailable() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection c = pool.requestConnection().orElseThrow();

        pool.releaseConnection(c);

        assertEquals(0, pool.getInUseCount());
        assertEquals(1, pool.getAvailableCount());
    }

    @Test
    void releasingNullIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        assertThrows(IllegalArgumentException.class, () -> pool.releaseConnection(null));
    }

    @Test
    void releasingTwiceIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection c = pool.requestConnection().orElseThrow();
        pool.releaseConnection(c);

        assertThrows(IllegalStateException.class, () -> pool.releaseConnection(c));
        assertEquals(1, pool.getAvailableCount());
    }

    @Test
    void releasingForeignConnectionIsRejected() {
        ConnectionPool pool = new ConnectionPool(2);
        Connection foreign = new Connection(99);

        assertThrows(IllegalArgumentException.class, () -> pool.releaseConnection(foreign));
        assertEquals(0, pool.getAvailableCount());
    }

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
