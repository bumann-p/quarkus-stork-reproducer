package org.acme;

import jakarta.enterprise.context.RequestScoped;

/**
 * Request-scoped state that the resource sets and a client request filter reads.
 */
@RequestScoped
public class CallerInfo {

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
