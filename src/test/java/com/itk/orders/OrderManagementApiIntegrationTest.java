package com.itk.orders;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itk.orders.entity.Product;
import com.itk.orders.repository.OrderRepository;
import com.itk.orders.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderManagementApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    void shouldCreateAndManageProduct() throws Exception {
        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bluetooth Speaker",
                                  "description": "Portable speaker with deep bass",
                                  "price": 2499.99,
                                  "quantityInStock": 8
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Bluetooth Speaker"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode created = objectMapper.readTree(response);
        long productId = created.get("productId").asLong();

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(2499.99));

        mockMvc.perform(put("/api/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bluetooth Speaker Pro",
                                  "description": "Portable speaker with deep bass and longer battery",
                                  "price": 2999.99,
                                  "quantityInStock": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bluetooth Speaker Pro"));

        mockMvc.perform(delete("/api/products/{id}", productId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/{id}", productId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldPlaceAndReadOrderUsingObjectMapperJsonFlow() throws Exception {
        Product p1 = saveProduct("Laptop", "High performance laptop", "54999.00", 3);
        Product p2 = saveProduct("Mouse", "Wireless mouse", "999.00", 6);

        String response = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customer": {
                                    "firstName": "Shraddha",
                                    "lastName": "Gavade",
                                    "email": "shraddha.orders@example.com",
                                    "contactNumber": "+91-9876543210"
                                  },
                                  "productIds": [%d, %d],
                                  "shippingAddress": "Bangalore, Karnataka, India",
                                  "orderStatus": "CONFIRMED"
                                }
                                """.formatted(p1.getProductId(), p2.getProductId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customer.firstName").value("Shraddha"))
                .andExpect(jsonPath("$.products.length()").value(2))
                .andExpect(jsonPath("$.totalPrice").value(55998.00))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long orderId = objectMapper.readTree(response).get("orderId").asLong();

        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("CONFIRMED"))
                .andExpect(jsonPath("$.customer.email").value("shraddha.orders@example.com"));
    }

    @Test
    void shouldRejectInvalidProductRequest() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "description": "",
                                  "price": 0,
                                  "quantityInStock": -1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private Product saveProduct(String name, String description, String price, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setQuantityInStock(quantity);
        return productRepository.save(product);
    }
}
