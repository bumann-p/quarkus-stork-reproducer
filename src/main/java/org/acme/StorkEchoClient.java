package org.acme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Variant A: URL {@code stork://echo-service}, resolved through Stork's Eureka service discovery.
 */
@RegisterRestClient(configKey = "stork-echo")
@RegisterProvider(CallerHeaderFilter.class)
@Path("/echo")
public interface StorkEchoClient {

    @GET
    String echo();
}
