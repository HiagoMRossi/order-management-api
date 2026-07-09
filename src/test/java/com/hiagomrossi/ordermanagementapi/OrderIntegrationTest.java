package com.hiagomrossi.ordermanagementapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiagomrossi.ordermanagementapi.dto.OrderResponse;
import com.hiagomrossi.ordermanagementapi.entity.Customer;
import com.hiagomrossi.ordermanagementapi.entity.Product;
import com.hiagomrossi.ordermanagementapi.repository.CustomerRepository;
import com.hiagomrossi.ordermanagementapi.repository.OrderRepository;
import com.hiagomrossi.ordermanagementapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        customerRepository.deleteAll();
    }

    @Test
    void shouldCreateOrderAndCancelReturningStock() throws Exception {
        Customer customer = customerRepository.save(new Customer(null, "John Doe", "john.doe@example.com"));
        Product product = productRepository.save(
                new Product(null, "Mechanical Keyboard", "KEYBOARD-001", new BigDecimal("99.90"), 10));

        String createResponse = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "items": [
                                    {
                                      "productId": %d,
                                      "quantity": 2
                                    }
                                  ]
                                }
                                """.formatted(customer.getId(), product.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        OrderResponse createdOrder = objectMapper.readValue(createResponse, OrderResponse.class);
        Product productAfterOrder = productRepository.findById(product.getId()).orElseThrow();
        assertThat(productAfterOrder.getQuantity()).isEqualTo(8);

        mockMvc.perform(patch("/api/v1/orders/{id}/cancel", createdOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        Product productAfterCancel = productRepository.findById(product.getId()).orElseThrow();
        assertThat(productAfterCancel.getQuantity()).isEqualTo(10);
    }

    @Test
    void shouldReturnConflictForDuplicateCustomerEmailAndProductSku() throws Exception {
        customerRepository.save(new Customer(null, "John Doe", "john.doe@example.com"));
        productRepository.save(new Product(null, "Mechanical Keyboard", "KEYBOARD-001", new BigDecimal("99.90"), 10));

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jane Doe",
                                  "email": "john.doe@example.com"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email already registered: john.doe@example.com"));

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Gaming Keyboard",
                                  "sku": "KEYBOARD-001",
                                  "price": 129.90,
                                  "quantity": 5
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("SKU already registered: KEYBOARD-001"));
    }

    @Test
    void shouldPageAndFilterOrdersByStatus() throws Exception {
        Customer customer = customerRepository.save(new Customer(null, "John Doe", "john.doe@example.com"));
        Product product = productRepository.save(
                new Product(null, "Mechanical Keyboard", "KEYBOARD-001", new BigDecimal("99.90"), 10));

        OrderResponse firstOrder = createOrder(customer.getId(), product.getId(), 1);
        OrderResponse secondOrder = createOrder(customer.getId(), product.getId(), 1);

        mockMvc.perform(patch("/api/v1/orders/{id}/status", firstOrder.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "PAID"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        mockMvc.perform(get("/api/v1/orders")
                        .param("status", "PAID")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(firstOrder.getId()))
                .andExpect(jsonPath("$.content[0].status").value("PAID"));

        mockMvc.perform(get("/api/v1/orders")
                        .param("status", "CREATED")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(secondOrder.getId()))
                .andExpect(jsonPath("$.content[0].status").value("CREATED"));
    }

    private OrderResponse createOrder(Long customerId, Long productId, Integer quantity) throws Exception {
        String response = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "items": [
                                    {
                                      "productId": %d,
                                      "quantity": %d
                                    }
                                  ]
                                }
                                """.formatted(customerId, productId, quantity)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readValue(response, OrderResponse.class);
    }
}
