package com.globex.workforce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Entry point for the Globex Workforce monolith.
 *
 * <p>Packaged as a WAR for deployment onto a shared Tomcat application server, so it
 * extends {@link SpringBootServletInitializer} as well as exposing a {@code main} method.
 * Part of the legacy footprint targeted for modernization (WAR -> executable JAR).
 */
@SpringBootApplication
public class WorkforceApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(WorkforceApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(WorkforceApplication.class, args);
    }
}
