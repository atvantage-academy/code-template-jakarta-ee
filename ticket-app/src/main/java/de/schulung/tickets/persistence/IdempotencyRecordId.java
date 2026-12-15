package de.schulung.tickets.persistence;

import java.io.Serializable;

/**
 * The primary key of an IdempotencyRecordEntity: operation
 * and key together. The same key may be used for two
 * operations - it is unique only within its operation.
 * <p>
 * An id class (@IdClass): its fields have the names of the
 * two @Id fields of the entity. Since Jakarta Persistence
 * 3.2, it may be a record, which brings equals and hashCode.
 */
public record IdempotencyRecordId(
    String operation,
    String key
) implements Serializable {
}
