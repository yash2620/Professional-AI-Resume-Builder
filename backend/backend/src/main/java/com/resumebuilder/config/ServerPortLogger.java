package com.resumebuilder.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ServerPortLogger {

    private static final Logger log = LoggerFactory.getLogger(ServerPortLogger.class);

    @EventListener
    public void onWebServerReady(ServletWebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        String message = String.format("""

                =====================================
                  Backend is running on port: %s
                  API URL: http://localhost:%s/api/v1
                =====================================
                """, port, port);
        log.info(message);
    }
}
