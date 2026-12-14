package org.acme;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestContext;
import org.jboss.resteasy.reactive.client.spi.ResteasyReactiveClientRequestFilter;

/**
 * Does what {@code StorkClientRequestFilter} does when the service discovery completes asynchronously: suspends the
 * filter chain and resumes it from another thread.
 */
@Priority(Priorities.AUTHENTICATION)
public class AsyncResumeFilter implements ResteasyReactiveClientRequestFilter {

    @Override
    public void filter(ResteasyReactiveClientRequestContext requestContext) {
        requestContext.suspend();
        CompletableFuture.delayedExecutor(10, TimeUnit.MILLISECONDS).execute(requestContext::resume);
    }
}
