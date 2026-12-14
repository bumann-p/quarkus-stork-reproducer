package org.acme;

import static io.restassured.RestAssured.get;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Each call sets request-scoped state in the resource; {@link CallerHeaderFilter} reads it in the REST Client. All
 * calls are expected to succeed.
 */
@QuarkusTest
@WithTestResource(EurekaResource.class)
class RequestContextAfterAsyncFilterTest {

    @Test
    void storkEurekaDiscovery() throws InterruptedException {
        List<Integer> statuses = new ArrayList<>();
        // first call: Stork fetches the instances from Eureka, the selection completes asynchronously
        statuses.add(get("/hello/stork").statusCode());
        // within refresh-period (1S): instances come from the cache, the selection completes synchronously
        statuses.add(get("/hello/stork").statusCode());
        Thread.sleep(1500);
        // cache older than refresh-period: Stork fetches again, asynchronously
        statuses.add(get("/hello/stork").statusCode());

        assertEquals(List.of(200, 200, 200), statuses);
    }

    @Test
    void filterResumingFromAnotherThread() throws InterruptedException {
        // same call pattern as storkEurekaDiscovery; AsyncResumeFilter suspends and resumes on every call
        List<Integer> statuses = new ArrayList<>();
        statuses.add(get("/hello/async-filter").statusCode());
        statuses.add(get("/hello/async-filter").statusCode());
        Thread.sleep(1500);
        statuses.add(get("/hello/async-filter").statusCode());

        assertEquals(List.of(200, 200, 200), statuses);
    }
}
