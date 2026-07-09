package com.hiagomrossi.ordermanagementapi.service;

import com.hiagomrossi.ordermanagementapi.dto.CreateOrderRequest;
import com.hiagomrossi.ordermanagementapi.dto.OrderItemRequest;
import com.hiagomrossi.ordermanagementapi.dto.OrderItemResponse;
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
import com.hiagomrossi.ordermanagementapi.exception.OrderNotFoundException;
import com.hiagomrossi.ordermanagementapi.exception.ProductNotFoundException;
import com.hiagomrossi.ordermanagementapi.repository.CustomerRepository;
import com.hiagomrossi.ordermanagementapi.repository.OrderRepository;
import com.hiagomrossi.ordermanagementapi.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));

        Order order = new Order();
        order.setCustomer(customer);

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ProductNotFoundException(itemRequest.getProductId()));

            if (product.getQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(product.getName());
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.calculateSubtotal();

            product.setQuantity(product.getQuantity() - itemRequest.getQuantity());

            order.getItems().add(item);
        }

        order.calculateTotalAmount();

        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = status == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);

        return orders.map(this::mapToOrderResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = findOrderById(id);

        return mapToOrderResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        Order order = findOrderById(id);

        changeStatus(order, request.getStatus());
        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);
    }

    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = findOrderById(id);

        changeStatus(order, OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);
    }

    private Order findOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private void changeStatus(Order order, OrderStatus nextStatus) {
        OrderStatus currentStatus = order.getStatus();

        if (!isAllowedTransition(currentStatus, nextStatus)) {
            throw new InvalidOrderStatusTransitionException(currentStatus, nextStatus);
        }

        if (nextStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        order.setStatus(nextStatus);
    }

    private boolean isAllowedTransition(OrderStatus currentStatus, OrderStatus nextStatus) {
        return (currentStatus == OrderStatus.CREATED && nextStatus == OrderStatus.PAID)
                || (currentStatus == OrderStatus.PAID && nextStatus == OrderStatus.SHIPPED)
                || (currentStatus == OrderStatus.CREATED && nextStatus == OrderStatus.CANCELLED)
                || (currentStatus == OrderStatus.PAID && nextStatus == OrderStatus.CANCELLED);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
        }
    }

    private OrderResponse mapToOrderResponse(Order order) {
        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(this::mapToOrderItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items
        );
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
