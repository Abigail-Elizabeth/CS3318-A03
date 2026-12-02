package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class ConnectionPoolTest {
    @Test
    void reportsCapacityItWasCreatedWith() {
        ConnectionPool pool = new ConnectionPool(5);
        assertEquals(5, pool.getCapacity());
    }
}
