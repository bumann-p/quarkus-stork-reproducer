package org.acme;

import io.quarkus.arc.Arc;
import io.smallrye.common.vertx.VertxContext;
import io.vertx.core.Context;
import io.vertx.core.Vertx;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import org.jboss.logging.Logger;

/**
 * An ordinary client request filter without {@code @Priority} (so {@code Priorities.USER}, 5000): it copies a value
 * from a request-scoped bean into a header. It runs after {@code StorkClientRequestFilter} (1000).
 */
public class CallerHeaderFilter implements ClientRequestFilter {

    private static final Logger LOG = Logger.getLogger(CallerHeaderFilter.class);

    @Inject
    CallerInfo callerInfo;

    @Override
    public void filter(ClientRequestContext requestContext) {
        Context context = Vertx.currentContext();
        LOG.infof("CallerHeaderFilter: thread=%s context=%s duplicated=%s requestContextActive=%s",
                Thread.currentThread().getName(),
                context == null ? null : context.getClass().getSimpleName(),
                VertxContext.isDuplicatedContext(context),
                Arc.container().requestContext().isActive());
        requestContext.getHeaders().putSingle("X-Caller", callerInfo.getName());
    }
}
