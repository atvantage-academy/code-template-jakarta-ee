package de.schulung.tickets.domain;

/**
 * What the domain needs to know about users - without knowing where they come from.
 * The domain defines this interface; an adapter in the outer ring implements it.
 */
public interface UserDirectory {

  boolean exists(String login);
}
