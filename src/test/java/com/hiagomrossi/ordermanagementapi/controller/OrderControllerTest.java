package com.hiagomrossi.ordermanagementapi.controller;

import com.hiagomrossi.ordermanagementapi.dto.OrderResponse;
import com.hiagomrossi.ordermanagementapi.enums.OrderStatus;
import com.hiagomrossi.ordermanagementapi.exception.GlobalExceptionHandler;
import com.hiagomrossi.ordermanagementapi.exception.InsufficientStockException;
import com.hiagomrossi.ordermanagementapi.exception.InvalidOrderStatusTransitionException;
import com.hiagomrossi.ordermanagementapi.exception.OrderNotFoundException;
import com.hiagomrossi.ordermanagementapi.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void shouldReturnPagedOrdersFilteredByStatus() throws Exception {
        OrderResponse order = orderResponse(OrderStatus.CREATED);

        when(orderService.getAllOrders(eq(OrderStatus.CREATED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(order)));

        mockMvc.perform(get("/api/v1/orders")
                        .param("status", "CREATED")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].status").value("CREATED"));
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        when(orderService.getOrderById(99L)).thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(get("/api/v1/orders/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Order not found with id: 99"));
    }

    @Test
    void shouldReturnConflictWhenStockIsInsufficient() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new InsufficientStockException("Mechanical Keyboard"));

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": 1,
                                  "items": [
                                    {
                                      "productId": 1,
                                      "quantity": 99
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Insufficient stock for product: Mechanical Keyboard"));
    }

    @Test
    void shouldReturnConflictWhenStatusTransitionIsInvalid() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), any()))
                .thenThrow(new InvalidOrderStatusTransitionException(OrderStatus.SHIPPED, OrderStatus.CANCELLED));

        mockMvc.perform(patch("/api/v1/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "CANCELLED"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Cannot change order status from SHIPPED to CANCELLED"));
    }

    @Test
    void shouldCancelOrder() throws Exception {
        when(orderService.cancelOrder(1L)).thenReturn(orderResponse(OrderStatus.CANCELLED));

        mockMvc.perform(patch("/api/v1/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    private OrderResponse orderResponse(OrderStatus status) {
        return new OrderResponse(
                1L,
                1L,
                "John Doe",
                status,
                new BigDecimal("199.80"),
                LocalDateTime.now(),
                List.of()
        );
    }
}
