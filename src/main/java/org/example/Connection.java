package org.example;

/**
 * A minimal stand-in for a network connection, identified by an integer id.
 * <p>The assignment does not require a real network connection, so this class
 * only carries an id. That is enough for {@link ConnectionPool} to track which
 * connections are available or in use.
 * <p>Design notes:
 * <ul>
 *   <li>The class is immutable: the id is fixed at construction.</li>
 *   <li>The constructor is package-private, so connections are normally created
 *       only by {@link ConnectionPool}. Tests in the same package can still
 *       create "foreign" connections to check that invalid releases are rejected.</li>
 *   <li>{@code equals} and {@code hashCode} are not overridden, so connections
 *       are compared by identity. Two connections with the same id are
 *       different connections.</li>
 * </ul>
 */
public final class Connection {
    /** The identifier assigned to this connection. */
    private final int id;

    /**
     * Creates a connection with the given id.
     * @param id the identifier for this connection
     */
    Connection(int id) {
        this.id = id;
    }

    /**
     * Returns the identifier of this connection.
     * @return the id assigned at construction
     */
    public int getId() {
        return id;
    }
}
