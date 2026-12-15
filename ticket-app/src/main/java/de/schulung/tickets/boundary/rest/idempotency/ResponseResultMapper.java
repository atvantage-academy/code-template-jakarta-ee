package de.schulung.tickets.boundary.rest.idempotency;

import de.schulung.tickets.shared.idempotency.IdempotentResultMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.lang.reflect.Type;
import java.net.URI;

/**
 * Stores the Response of an idempotent resource method and
 * rebuilds it for a repetition: status, Location and body.
 * The interceptor in shared.idempotency does not know
 * Jakarta REST - it finds this mapper as a CDI bean by the
 * return type of the method.
 */
@ApplicationScoped
public class ResponseResultMapper
    implements IdempotentResultMapper {

  private static final Jsonb JSONB = JsonbBuilder.create();

  @Override
  public boolean supports(Class<?> type) {
    return Response.class.isAssignableFrom(type);
  }

  @Override
  public String toStored(Object result) {
    Response response = (Response) result;
    // Only a success is final; after an error response, the
    // client may send the corrected request with the same
    // key.
    if (response.getStatusInfo().getFamily()
        != Response.Status.Family.SUCCESSFUL) {
      return null;
    }
    Object entity = response.getEntity();
    URI location = response.getLocation();
    return JSONB.toJson(new RecordedResponse(
        response.getStatus(),
        location == null ? null : location.toString(),
        entity == null ? null : JSONB.toJson(entity)
    ));
  }

  @Override
  public Object fromStored(String stored, Type type) {
    RecordedResponse recorded = JSONB
        .fromJson(stored, RecordedResponse.class);
    Response.ResponseBuilder builder = Response
        .status(recorded.status());
    if (recorded.location() != null) {
      builder.location(URI.create(recorded.location()));
    }
    if (recorded.body() != null) {
      builder
          .type(MediaType.APPLICATION_JSON)
          .entity(recorded.body());
    }
    return builder.build();
  }

}
