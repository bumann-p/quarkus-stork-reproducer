package org.acme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;

/**
 * The service the REST Clients call.
 */
@Path("/echo")
public class EchoResource {

    @GET
    public String echo(@HeaderParam("X-Caller") String caller) {
        return "hello " + caller;
    }
}
