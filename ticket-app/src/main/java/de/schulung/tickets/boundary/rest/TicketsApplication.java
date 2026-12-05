package de.schulung.tickets.boundary.rest;

import jakarta.annotation.security.DeclareRoles;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.auth.LoginConfig;

/**
 * Activates Jakarta REST: all resources live under /api.
 * Callers authenticate with a JWT (Authorization: Bearer …); the role comes from its groups.
 */
@ApplicationPath("api")
@LoginConfig(authMethod = "MP-JWT")
@DeclareRoles("agent")
public class TicketsApplication extends Application {
}
