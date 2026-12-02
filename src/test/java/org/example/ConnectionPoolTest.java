package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;


public class ConnectionPoolTest {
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
}
