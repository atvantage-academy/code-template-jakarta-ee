package de.schulung.tickets.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

/**
 * Stores the used idempotency keys with Jakarta Persistence -
 * for JpaIdempotentExecution, which implements the port of
 * shared.idempotency with it. It opens no transaction - it
 * joins the one of its caller.
 */
@ApplicationScoped
public class IdempotencyRecords {

  @PersistenceContext(unitName = "ticketsUnit")
  EntityManager entityManager;

  public Optional<IdempotencyRecordEntity> find(
      String operation,
      String key
  ) {
    return Optional.ofNullable(entityManager.find(
        IdempotencyRecordEntity.class,
        new IdempotencyRecordId(operation, key)
    ));
  }

  /**
   * Inserts the record at once, not only on commit - so a
   * key that another request has just inserted fails here.
   *
   * @return false if the key exists already
   */
  public boolean insert(IdempotencyRecordEntity record) {
    try {
      entityManager.persist(record);
      entityManager.flush();
      return true;
    } catch (PersistenceException e) {
      if (isDuplicateKey(e)) {
        return false;
      }
      throw e;
    }
  }

  // The provider wraps the error of the JDBC driver; the
  // driver reports a duplicate primary key as an integrity
  // constraint violation. Any other error stays an error.
  private static boolean isDuplicateKey(Throwable e) {
    for (Throwable t = e; t != null; t = t.getCause()) {
      if (t instanceof SQLIntegrityConstraintViolationException) {
        return true;
      }
    }
    return false;
  }

}
