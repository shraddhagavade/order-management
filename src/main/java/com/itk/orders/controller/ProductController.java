package com.itk.orders.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itk.orders.dto.ProductRequest;
import com.itk.orders.entity.Product;
import com.itk.orders.service.JsonBodyMapper;
import com.itk.orders.service.ProductService;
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
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final JsonBodyMapper jsonBodyMapper;

    public ProductController(ProductService productService, ObjectMapper objectMapper, JsonBodyMapper jsonBodyMapper) {
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.jsonBodyMapper = jsonBodyMapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getAllProducts() throws JsonProcessingException {
        return ResponseEntity.ok(objectMapper.writeValueAsString(productService.getAllProducts()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getProductById(@PathVariable Long id) throws JsonProcessingException {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(objectMapper.writeValueAsString(product));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> createProduct(@RequestBody String json) throws JsonProcessingException {
        ProductRequest request = jsonBodyMapper.readAndValidate(json, ProductRequest.class);
        Product created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(objectMapper.writeValueAsString(created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> updateProduct(@PathVariable Long id, @RequestBody String json) throws JsonProcessingException {
        ProductRequest request = jsonBodyMapper.readAndValidate(json, ProductRequest.class);
        Product updated = productService.updateProduct(id, request);
        return ResponseEntity.ok(objectMapper.writeValueAsString(updated));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
