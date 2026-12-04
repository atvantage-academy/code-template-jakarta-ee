package de.schulung.tickets.boundary.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates Jakarta REST: all resources live under /api.
 */
@ApplicationPath("api")
public class TicketsApplication extends Application {
}
