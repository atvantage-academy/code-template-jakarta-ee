package de.schulung.tickets.persistence;

import java.io.Serializable;
import java.util.Objects;

/**
 * The primary key of an IdempotencyRecordEntity: operation
 * and key together. The same key may be used for two
 * operations - it is unique only within its operation.
 * <p>
 * An id class (@IdClass): its fields have the names of the
 * two @Id fields of the entity. JPA wants a public class
 * with a constructor without parameters, equals and
 * hashCode.
 */
public class IdempotencyRecordId implements Serializable {

  private String operation;
  private String key;

  public IdempotencyRecordId() {
  }

  public IdempotencyRecordId(String operation, String key) {
    this.operation = operation;
    this.key = key;
  }

  public String getOperation() {
    return operation;
  }

  public String getKey() {
    return key;
  }

  @Override
  public boolean equals(Object o) {
    return o instanceof IdempotencyRecordId other
        && Objects.equals(operation, other.operation)
        && Objects.equals(key, other.key);
  }

  @Override
  public int hashCode() {
    return Objects.hash(operation, key);
  }

}
