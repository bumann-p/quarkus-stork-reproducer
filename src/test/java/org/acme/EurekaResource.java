package org.acme;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Starts the Eureka server that SmallRye Stork uses in its own Eureka tests and registers this application (the
 * test instance on {@code quarkus.http.test-port}) as {@code echo-service}.
 */
public class EurekaResource implements QuarkusTestResourceLifecycleManager {

    private static final int EUREKA_PORT = 8761;
    private static final String APPLICATION = "echo-service";
    private static final String INSTANCE_ID = "echo-service-1";
    // quarkus.http.test-port in application.properties
    private static final int APPLICATION_PORT = 18081;

    private final HttpClient http = HttpClient.newHttpClient();
    private GenericContainer<?> eureka;

    @Override
    public Map<String, String> start() {
        eureka = new GenericContainer<>(DockerImageName.parse("quay.io/amunozhe/eureka-server:0.3"))
                .withExposedPorts(EUREKA_PORT);
        eureka.start();
        String eurekaUrl = "http://" + eureka.getHost() + ":" + eureka.getMappedPort(EUREKA_PORT);
        try {
            register(eurekaUrl);
            waitForInstance(eurekaUrl);
        } catch (IOException e) {
            throw new IllegalStateException("Registration in Eureka failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while registering in Eureka", e);
        }
        return Map.of(
                "quarkus.stork.echo-service.service-discovery.eureka-host", eureka.getHost(),
                "quarkus.stork.echo-service.service-discovery.eureka-port",
                String.valueOf(eureka.getMappedPort(EUREKA_PORT)));
    }

    @Override
    public void stop() {
        if (eureka != null) {
            eureka.stop();
        }
    }

    // same registration as in SmallRye Stork's EurekaDiscoveryTest
    private void register(String eurekaUrl) throws IOException, InterruptedException {
        String instance = """
                {"instance": {
                  "hostName": "localhost", "instanceId": "%s", "app": "%s", "ipAddr": "127.0.0.1", "vipAddress": "%2$s",
                  "port": {"$": %d, "@enabled": "true"}, "status": "UP",
                  "dataCenterInfo": {"@class": "com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo", "name": "MyOwn"},
                  "leaseInfo": {"renewalIntervalInSecs": 10000, "durationInSecs": 10000}
                }}
                """.formatted(INSTANCE_ID, APPLICATION, APPLICATION_PORT);
        HttpRequest request = HttpRequest.newBuilder(URI.create(eurekaUrl + "/eureka/apps/" + APPLICATION))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(instance))
                .build();
        int status = http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        if (status != 204) {
            throw new IllegalStateException("Eureka answered the registration with " + status);
        }
    }

    private void waitForInstance(String eurekaUrl) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(eurekaUrl + "/eureka/apps/" + APPLICATION))
                .header("Accept", "application/json")
                .build();
        Instant deadline = Instant.now().plus(Duration.ofSeconds(30));
        while (Instant.now().isBefore(deadline)) {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 && response.body().contains(INSTANCE_ID)) {
                return;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("Instance " + INSTANCE_ID + " did not show up in Eureka");
    }
}
