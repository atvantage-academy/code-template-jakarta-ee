package de.schulung.tickets.boundary.rest.idempotency;

/**
 * What the REST boundary stores of a response to answer a
 * repetition the same way: the status, the Location header
 * and the body as JSON. A record, because a
 * jakarta.ws.rs.core.Response cannot be stored - the
 * ResponseResultMapper translates between the two.
 */
public record RecordedResponse(
    int status,
    String location,
    String body
) {
}
