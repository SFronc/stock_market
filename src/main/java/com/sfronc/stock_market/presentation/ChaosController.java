package com.sfronc.stock_market.presentation;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChaosController {
    private final ApplicationContext applicationContext;

    public ChaosController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @PostMapping("/chaos")
    public ResponseEntity<Void> killThisInstance() {
        Thread shutdownThread = new Thread(() -> {
            try {
                Thread.sleep(150);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            int exitCode = SpringApplication.exit(applicationContext, () -> 1);
            System.exit(exitCode);
        }, "chaos-shutdown");

        shutdownThread.setDaemon(false);
        shutdownThread.start();

        return ResponseEntity.ok().build();
    }
}
