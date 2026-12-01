package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.client.ProductResponse;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderItemResponse;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderStatus;
import com.example.orderservice.exception.InsufficientStockException;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Plain unit test: no Spring context, no database, no HTTP. Mockito provides fake
 * ProductClient and OrderRepository objects, and {@code @InjectMocks} passes them to
 * OrderService's constructor (the same constructor Spring uses for injection).
 * pytest analogy: {@code OrderService(repo=Mock(), client=Mock())}.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private ProductClient productClient;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private static final ProductResponse HEADPHONES =
            new ProductResponse(1L, "Wireless Headphones", new BigDecimal("89.99"), 10);
    private static final ProductResponse KEYBOARD =
            new ProductResponse(2L, "Mechanical Keyboard", new BigDecimal("129.00"), 3);

    @Test
    void createOrder_success_savesPendingOrderWithSnapshotsAndTotal() {
        given(productClient.findById(1L)).willReturn(Optional.of(HEADPHONES));
        given(productClient.findById(2L)).willReturn(Optional.of(KEYBOARD));
        given(orderRepository.save(any(Order.class))).willAnswer(invocation -> invocation.getArgument(0));

        OrderResponse result = orderService.createOrder(request(line(1L, 2), line(2L, 1)));

        assertThat(result.status()).isEqualTo(OrderStatus.PENDING);
        // 2 x 89.99 + 1 x 129.00
        assertThat(result.totalAmount()).isEqualByComparingTo("308.98");
        assertThat(result.items())
                .extracting(OrderItemResponse::productName, OrderItemResponse::unitPrice, OrderItemResponse::quantity)
                .containsExactly(
                        tuple("Wireless Headphones", new BigDecimal("89.99"), 2),
                        tuple("Mechanical Keyboard", new BigDecimal("129.00"), 1));

        ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(saved.capture());
        assertThat(saved.getValue().getItems()).allSatisfy(item -> assertThat(item.getOrder()).isSameAs(saved.getValue()));
    }

    @Test
    void createOrder_unknownProduct_throwsAndSavesNothing() {
        given(productClient.findById(42L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(request(line(42L, 1))))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("42");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_insufficientStock_throwsAndSavesNothing() {
        given(productClient.findById(2L)).willReturn(Optional.of(KEYBOARD)); // stock = 3

        assertThatThrownBy(() -> orderService.createOrder(request(line(2L, 5))))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("requested 5, available 3");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_duplicateLines_areMergedBeforeTheStockCheck() {
        given(productClient.findById(2L)).willReturn(Optional.of(KEYBOARD)); // stock = 3

        // 2 + 2 = 4 > 3, even though each line alone would pass
        assertThatThrownBy(() -> orderService.createOrder(request(line(2L, 2), line(2L, 2))))
                .isInstanceOf(InsufficientStockException.class);

        verify(orderRepository, never()).save(any());
    }

    private static CreateOrderRequest request(OrderItemRequest... lines) {
        return new CreateOrderRequest(List.of(lines));
    }

    private static OrderItemRequest line(Long productId, int quantity) {
        return new OrderItemRequest(productId, quantity);
    }
}
