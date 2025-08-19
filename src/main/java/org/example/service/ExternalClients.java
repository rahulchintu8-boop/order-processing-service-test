package org.example.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.example.exception.handlers.Exceptions;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.CompletableFuture;


@Component
public class ExternalClients {
    private final Random random = new Random();

    @CircuitBreaker(name = "payment", fallbackMethod = "paymentFallback")
    @TimeLimiter(name = "payment")
    public CompletableFuture<Boolean> collectPayment(String customerId, String sku, int amountCents) {
        return CompletableFuture.supplyAsync(() -> {
            simulateLatency(100, 800);
            if (random.nextInt(10) < 2) { // 20% failure
                throw new Exceptions.DownstreamUnavailableException("payment");
            }
            return true;
        });
    }

    private CompletableFuture<Boolean> paymentFallback(String customerId, String sku, int amountCents, Throwable t) {
        return CompletableFuture.completedFuture(false);
    }

    @CircuitBreaker(name = "inventory", fallbackMethod = "inventoryFallback")
    @TimeLimiter(name = "inventory")
    public CompletableFuture<Boolean> reserveInventory(String sku, int qty) {
        return CompletableFuture.supplyAsync(() -> {
            simulateLatency(50, 500);
            if (random.nextInt(10) < 2) { // 20% failure
                throw new Exceptions.DownstreamUnavailableException("inventory");
            }
            return true;
        });
    }

    private CompletableFuture<Boolean> inventoryFallback(String sku, int qty, Throwable t) {
        return CompletableFuture.completedFuture(false);
    }

    private void simulateLatency(int minMs, int maxMs) {
        try { Thread.sleep(minMs + random.nextInt(Math.max(1, maxMs - minMs))); } catch (InterruptedException ignored) {}
    }
}
