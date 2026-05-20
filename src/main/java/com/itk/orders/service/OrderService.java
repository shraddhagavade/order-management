package com.itk.orders.service;

import com.itk.orders.dto.CustomerRequest;
import com.itk.orders.dto.OrderRequest;
import com.itk.orders.entity.Customer;
import com.itk.orders.entity.Product;
import com.itk.orders.entity.StoreOrder;
import com.itk.orders.exception.InsufficientStockException;
import com.itk.orders.exception.ResourceNotFoundException;
import com.itk.orders.repository.CustomerRepository;
import com.itk.orders.repository.OrderRepository;
import com.itk.orders.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public StoreOrder createOrder(OrderRequest request) {
        List<Product> products = resolveProducts(request.getProductIds());
        Customer customer = resolveCustomer(request.getCustomer());

        StoreOrder order = new StoreOrder();
        order.setCustomer(customer);
        order.setProducts(products);
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress(request.getShippingAddress());
        order.setOrderStatus(request.getOrderStatus());
        order.setTotalPrice(calculateTotalAndUpdateStock(products));
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public StoreOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));
    }

    @Transactional
    public StoreOrder updateOrder(Long id, OrderRequest request) {
        StoreOrder existingOrder = getOrderById(id);
        List<Product> products = resolveProducts(request.getProductIds());
        Customer customer = resolveCustomer(request.getCustomer());

        existingOrder.setCustomer(customer);
        existingOrder.setProducts(products);
        existingOrder.setShippingAddress(request.getShippingAddress());
        existingOrder.setOrderStatus(request.getOrderStatus());
        existingOrder.setTotalPrice(calculateOrderTotal(products));
        return orderRepository.save(existingOrder);
    }

    @Transactional
    public void deleteOrder(Long id) {
        StoreOrder order = getOrderById(id);
        orderRepository.delete(order);
    }

    private List<Product> resolveProducts(List<Long> productIds) {
        List<Product> products = new ArrayList<>();
        for (Long productId : productIds) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + productId));
            products.add(product);
        }
        return products;
    }

    private Customer resolveCustomer(CustomerRequest request) {
        return customerRepository.findByEmail(request.getEmail())
                .map(existing -> updateCustomer(existing, request))
                .orElseGet(() -> createCustomer(request));
    }

    private Customer updateCustomer(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setContactNumber(request.getContactNumber());
        return customerRepository.save(customer);
    }

    private Customer createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setContactNumber(request.getContactNumber());
        return customerRepository.save(customer);
    }

    private BigDecimal calculateTotalAndUpdateStock(List<Product> products) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            if (product.getQuantityInStock() <= 0) {
                throw new InsufficientStockException("Product out of stock: " + product.getName());
            }
            product.setQuantityInStock(product.getQuantityInStock() - 1);
            total = total.add(product.getPrice());
        }
        return total;
    }

    private BigDecimal calculateOrderTotal(List<Product> products) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            total = total.add(product.getPrice());
        }
        return total;
    }
}
