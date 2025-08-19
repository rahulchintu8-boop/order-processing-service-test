package org.example.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.example.dto.Order;
import org.example.dto.OrderDtos;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    @Autowired
    private  OrderService service;


    @PostMapping
    public CompletableFuture<ResponseEntity<OrderDtos.OrderResponse>> create(@Valid @RequestBody OrderDtos.OrderRequest req) {
        return service.createOrderAsync(req)
                .thenApply(order -> ResponseEntity.created(URI.create("/api/v1/orders/" + order.getId()))
                        .body(new OrderDtos.OrderResponse(order.getId(), order.getStatus())));
    }

    @PostMapping("/bulk")
    public CompletableFuture<ResponseEntity<List<OrderDtos.OrderResponse>>> bulk(@Valid @RequestBody OrderDtos.BulkOrderRequest bulkReq) {
        return service.createBulkAsync(bulkReq.orders())
                .thenApply(list -> ResponseEntity.accepted().body(
                        list.stream().map(o -> new OrderDtos.OrderResponse(o.getId(), o.getStatus())).toList()
                ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable @NotBlank String id) {
        return ResponseEntity.ok(service.getOrder(id));
    }
}
