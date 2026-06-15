package com.resumebuilder.config;

import java.io.IOException;
import java.net.ServerSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class PortFallbackCustomizer implements WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {

    private static final Logger log = LoggerFactory.getLogger(PortFallbackCustomizer.class);
    private static final int MAX_PORT_ATTEMPTS = 100;

    private final Environment environment;

    public PortFallbackCustomizer(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void customize(ConfigurableServletWebServerFactory factory) {
        int configuredPort = environment.getProperty("server.port", int.class, 8080);
        if (configuredPort == 0) {
            return;
        }

        if (isPortAvailable(configuredPort)) {
            log.info("Port {} is available", configuredPort);
            return;
        }

        log.warn("Port {} is already in use, searching for alternative...", configuredPort);

        for (int port = configuredPort + 1; port < configuredPort + MAX_PORT_ATTEMPTS; port++) {
            if (isPortAvailable(port)) {
                log.info("Falling back to port {}", port);
                factory.setPort(port);
                return;
            }
        }

        log.warn("No alternative port found in range {}-{}, using random port", configuredPort + 1, configuredPort + MAX_PORT_ATTEMPTS - 1);
        factory.setPort(0);
    }

    private boolean isPortAvailable(int port) {
        try (ServerSocket ss = new ServerSocket(port)) {
            ss.setReuseAddress(true);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
