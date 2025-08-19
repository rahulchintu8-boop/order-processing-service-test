package org.example.service;

import org.example.dto.Order;
import org.example.dto.OrderDtos;
import org.example.exception.handlers.Exceptions;
import org.example.repository.OrderRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository repo;
    private final ExternalClients clients;
    private final TaskExecutor orderExecutor;
    private final ConcurrentLinkedQueue<String> backgroundQueue = new ConcurrentLinkedQueue<>();

    public OrderService(OrderRepository repo, ExternalClients clients, TaskExecutor orderExecutor) {
        this.repo = repo;
        this.clients = clients;
        this.orderExecutor = orderExecutor;
    }

    public CompletableFuture<Order> createOrderAsync(OrderDtos.OrderRequest req) {
        Order order = new Order(req.customerId(), req.sku(), req.quantity(), req.unitPrice());
        repo.save(order);

        int amountCents = req.unitPrice().multiply(new BigDecimal(req.quantity())).multiply(new BigDecimal("100")).intValue();

        CompletableFuture<Boolean> payment = clients.collectPayment(req.customerId(), req.sku(), amountCents);
        CompletableFuture<Boolean> reserved = clients.reserveInventory(req.sku(), req.quantity());

        return payment.thenCombineAsync(reserved, (paid, inv) -> {
            if (paid && inv) {
                order.setStatus("CONFIRMED");
                enqueueBackgroundTasks(order.getId());
            } else {
                order.setStatus("PENDING_MANUAL_REVIEW");
            }
            return order;
        }, orderExecutor);
    }

    @Cacheable(cacheNames = "orders", key = "#id")
    public Order getOrder(String id) {
        return repo.findById(id).orElseThrow(() -> new Exceptions.OrderNotFoundException(id));
    }

    public CompletableFuture<List<Order>> createBulkAsync(List<OrderDtos.OrderRequest> requests) {
        List<CompletableFuture<Order>> futures = requests.stream()
                .map(this::createOrderAsync)
                .collect(Collectors.toList());
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
    }

    private void enqueueBackgroundTasks(String orderId) {
        backgroundQueue.offer(orderId);
        processBackgroundTasks();
    }

    @Async("orderExecutor")
    protected void processBackgroundTasks() {
        String id;
        while ((id = backgroundQueue.poll()) != null) {
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        }
    }
}
