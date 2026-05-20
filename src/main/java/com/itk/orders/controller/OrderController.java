package com.itk.orders.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itk.orders.dto.OrderRequest;
import com.itk.orders.entity.StoreOrder;
import com.itk.orders.service.JsonBodyMapper;
import com.itk.orders.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;
    private final JsonBodyMapper jsonBodyMapper;

    public OrderController(OrderService orderService, ObjectMapper objectMapper, JsonBodyMapper jsonBodyMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
        this.jsonBodyMapper = jsonBodyMapper;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createOrder(@RequestBody String json) throws JsonProcessingException {
        OrderRequest request = jsonBodyMapper.readAndValidate(json, OrderRequest.class);
        StoreOrder order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(objectMapper.writeValueAsString(order));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getOrderById(@PathVariable Long id) throws JsonProcessingException {
        StoreOrder order = orderService.getOrderById(id);
        return ResponseEntity.ok(objectMapper.writeValueAsString(order));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateOrder(@PathVariable Long id, @RequestBody String json) throws JsonProcessingException {
        OrderRequest request = jsonBodyMapper.readAndValidate(json, OrderRequest.class);
        StoreOrder order = orderService.updateOrder(id, request);
        return ResponseEntity.ok(objectMapper.writeValueAsString(order));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
    }
}
