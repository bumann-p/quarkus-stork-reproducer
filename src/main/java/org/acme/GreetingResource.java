package org.acme;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Blocking endpoints (worker thread, request context active) that set request-scoped state and call a REST Client.
 */
@Path("/hello")
public class GreetingResource {

    @Inject
    CallerInfo callerInfo;

    @RestClient
    StorkEchoClient storkEchoClient;

    @RestClient
    AsyncFilterEchoClient asyncFilterEchoClient;

    @GET
    @Path("/stork")
    public String viaStork() {
        callerInfo.setName("alice");
        return storkEchoClient.echo();
    }

    @GET
    @Path("/async-filter")
    public String viaAsyncFilter() {
        callerInfo.setName("alice");
        return asyncFilterEchoClient.echo();
    }
}
