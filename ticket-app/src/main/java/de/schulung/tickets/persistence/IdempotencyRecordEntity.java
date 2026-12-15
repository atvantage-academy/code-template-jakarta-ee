package de.schulung.tickets.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * How a used idempotency key is stored: its operation and the
 * key, the fingerprint of its call and the recorded result
 * as text.
 * Technical data, not of the domain - there is no domain
 * model for it.
 */
@Entity(name = "IdempotencyRecord")
@Table(name = "IDEMPOTENCY_KEYS")
@IdClass(IdempotencyRecordId.class)
public class IdempotencyRecordEntity {

  // Operation and key together are the primary key: a
  // second insert of the same key for the same operation
  // fails in the database.
  @Id
  @Column(name = "OPERATION", length = 100)
  private String operation;
  @Id
  @Column(name = "IDEMPOTENCY_KEY", length = 255)
  private String key;
  @Column(name = "FINGERPRINT", length = 64)
  private String fingerprint;
  // What the IdempotentResultMapper made of the result - for
  // the REST API the status, Location and body as JSON.
  @Column(name = "RESULT", length = 4000)
  private String result;
  @Column(name = "CREATED_AT")
  private LocalDateTime createdAt;

  public String getOperation() {
    return operation;
  }

  public void setOperation(String operation) {
    this.operation = operation;
  }

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public String getFingerprint() {
    return fingerprint;
  }

  public void setFingerprint(String fingerprint) {
    this.fingerprint = fingerprint;
  }

  public String getResult() {
    return result;
  }

  public void setResult(String result) {
    this.result = result;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

}
