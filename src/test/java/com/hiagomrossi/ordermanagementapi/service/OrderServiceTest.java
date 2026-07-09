package com.hiagomrossi.ordermanagementapi.service;

import com.hiagomrossi.ordermanagementapi.dto.CreateOrderRequest;
import com.hiagomrossi.ordermanagementapi.dto.OrderItemRequest;
import com.hiagomrossi.ordermanagementapi.dto.OrderResponse;
import com.hiagomrossi.ordermanagementapi.dto.UpdateOrderStatusRequest;
import com.hiagomrossi.ordermanagementapi.entity.Customer;
import com.hiagomrossi.ordermanagementapi.entity.Order;
import com.hiagomrossi.ordermanagementapi.entity.OrderItem;
import com.hiagomrossi.ordermanagementapi.entity.Product;
import com.hiagomrossi.ordermanagementapi.enums.OrderStatus;
import com.hiagomrossi.ordermanagementapi.exception.CustomerNotFoundException;
import com.hiagomrossi.ordermanagementapi.exception.InsufficientStockException;
import com.hiagomrossi.ordermanagementapi.exception.InvalidOrderStatusTransitionException;
import com.hiagomrossi.ordermanagementapi.repository.CustomerRepository;
import com.hiagomrossi.ordermanagementapi.repository.OrderRepository;
import com.hiagomrossi.ordermanagementapi.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldCreateOrderAndReduceStock() {
        Customer customer = customer();
        Product product = product(10);
        CreateOrderRequest request = createOrderRequest(1L, 1L, 2);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("199.80");
        assertThat(response.getItems()).hasSize(1);
        assertThat(product.getQuantity()).isEqualTo(8);
    }

    @Test
    void shouldThrowWhenCustomerDoesNotExist() {
        CreateOrderRequest request = createOrderRequest(99L, 1L, 2);

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("Customer not found with id: 99");
    }

    @Test
    void shouldThrowWhenStockIsInsufficient() {
        Customer customer = customer();
        Product product = product(1);
        CreateOrderRequest request = createOrderRequest(1L, 1L, 2);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Insufficient stock for product: Mechanical Keyboard");
    }

    @Test
    void shouldUpdateStatusFromCreatedToPaid() {
        Order order = order(OrderStatus.CREATED, product(8), 2);
        UpdateOrderStatusRequest request = updateStatusRequest(OrderStatus.PAID);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldUpdateStatusFromPaidToShipped() {
        Order order = order(OrderStatus.PAID, product(8), 2);
        UpdateOrderStatusRequest request = updateStatusRequest(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldCancelPaidOrderAndRestoreStock() {
        Product product = product(8);
        Order order = order(OrderStatus.PAID, product, 2);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.cancelOrder(1L);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(product.getQuantity()).isEqualTo(10);
    }

    @Test
    void shouldRejectCancellingShippedOrder() {
        Product product = product(8);
        Order order = order(OrderStatus.SHIPPED, product, 2);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L))
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage("Cannot change order status from SHIPPED to CANCELLED");
        assertThat(product.getQuantity()).isEqualTo(8);
    }

    @Test
    void shouldReturnPagedOrdersFilteredByStatus() {
        Pageable pageable = PageRequest.of(0, 10);
        Order order = order(OrderStatus.CREATED, product(8), 2);
        Page<Order> page = new PageImpl<>(List.of(order), pageable, 1);

        when(orderRepository.findByStatus(OrderStatus.CREATED, pageable)).thenReturn(page);

        Page<OrderResponse> response = orderService.getAllOrders(OrderStatus.CREATED, pageable);

        assertThat(response.getTotalElements()).isEqualTo(1);
        assertThat(response.getContent().getFirst().getStatus()).isEqualTo(OrderStatus.CREATED);
        verify(orderRepository).findByStatus(OrderStatus.CREATED, pageable);
    }

    private CreateOrderRequest createOrderRequest(Long customerId, Long productId, Integer quantity) {
        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(productId);
        item.setQuantity(quantity);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(customerId);
        request.setItems(List.of(item));

        return request;
    }

    private UpdateOrderStatusRequest updateStatusRequest(OrderStatus status) {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(status);

        return request;
    }

    private Customer customer() {
        return new Customer(1L, "John Doe", "john.doe@example.com");
    }

    private Product product(Integer quantity) {
        return new Product(1L, "Mechanical Keyboard", "KEYBOARD-001", new BigDecimal("99.90"), quantity);
    }

    private Order order(OrderStatus status, Product product, Integer quantity) {
        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        item.calculateSubtotal();

        Order order = new Order(1L, customer(), List.of(item), status, BigDecimal.ZERO, LocalDateTime.now());
        order.calculateTotalAmount();

        return order;
    }
}
