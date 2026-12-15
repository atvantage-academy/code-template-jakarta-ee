package de.schulung.imports.boundary.rest;

import de.schulung.imports.boundary.batch.ImportJobs;
import de.schulung.imports.boundary.batch.ImportStatus;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.nio.file.Files;
import java.util.Map;

/**
 * Starts and observes imports. A job runs in the
 * background: POST answers at once with 202 Accepted and
 * the address of the execution, GET shows how far it got.
 */
@Path("imports")
@Produces(MediaType.APPLICATION_JSON)
public class ImportsResource {

  @Inject
  ImportJobs jobs;

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  public Response start(
      @Valid @NotNull ImportRequestDto request,
      @Context UriInfo uriInfo
  ) {
    java.nio.file.Path file =
        java.nio.file.Path.of(request.file());
    if (!Files.isReadable(file)) {
      return Response.status(Response.Status.BAD_REQUEST)
          .entity(Map.of("message",
              "cannot read " + request.file()))
          .build();
    }
    long id = jobs.start(file,
        request.chunkSize(), request.skipLimit(),
        request.itemDelayMillis());
    return accepted(id, uriInfo);
  }

  @GET
  @Path("{id}")
  public ImportStatus status(@PathParam("id") long id) {
    return jobs.status(id);
  }

  /**
   * Continues a stopped or failed import after its last
   * checkpoint - as a new execution with a new id.
   */
  @POST
  @Path("{id}/restart")
  public Response restart(
      @PathParam("id") long id,
      @Context UriInfo uriInfo
  ) {
    return accepted(jobs.restart(id), uriInfo);
  }

  @POST
  @Path("{id}/stop")
  public Response stop(
      @PathParam("id") long id,
      @Context UriInfo uriInfo
  ) {
    jobs.stop(id);
    return accepted(id, uriInfo);
  }

  private Response accepted(long id, UriInfo uriInfo) {
    return Response.accepted(jobs.status(id))
        .location(uriInfo.getBaseUriBuilder()
            .path(ImportsResource.class)
            .path(String.valueOf(id))
            .build())
        .build();
  }
}
