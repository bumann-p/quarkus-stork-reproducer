package org.acme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * Variant B: plain {@code http://} URL, no Stork; {@link AsyncResumeFilter} suspends and resumes the chain.
 */
@RegisterRestClient(configKey = "async-filter-echo")
@RegisterProvider(AsyncResumeFilter.class)
@RegisterProvider(CallerHeaderFilter.class)
@Path("/echo")
public interface AsyncFilterEchoClient {

    @GET
    String echo();
}
