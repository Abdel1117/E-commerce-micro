package com.example.orderservice.service;

import com.example.orderservice.client.ProductClient;
import com.example.orderservice.client.ProductResponse;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderItemRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.exception.InsufficientStockException;
import com.example.orderservice.exception.OrderNotFoundException;
import com.example.orderservice.exception.ProductNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    /**
     * Validates every line against product-service, then saves a PENDING order.
     *
     * <p>Deliberately NOT {@code @Transactional}: we make HTTP calls first, and keeping a DB
     * transaction (and a pooled connection) open while waiting on the network is a classic
     * anti-pattern. The final {@code save()} runs in its own short transaction (Spring Data
     * repository methods are transactional), and it inserts the order and its items atomically.
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        Order order = new Order(); // status = PENDING

        for (Map.Entry<Long, Integer> line : mergeQuantitiesByProduct(request.items()).entrySet()) {
            Long productId = line.getKey();
            int quantity = line.getValue();

            ProductResponse product = productClient.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));

            if (product.stock() < quantity) {
                throw new InsufficientStockException(productId, product.name(), quantity, product.stock());
            }

            // Snapshot name and price as they are right now.
            order.addItem(new OrderItem(product.id(), product.name(), product.price(), quantity));
        }

        // TODO (V4): reserve stock via events / Saga. Today we only CHECK stock, so two
        //  concurrent orders can both pass for the last unit. Next step: publish an
        //  OrderCreated event; product-service decrements stock (using Product.@Version)
        //  and replies StockReserved / StockRejected, which moves this order to
        //  CONFIRMED / CANCELLED.

        order.setTotalAmount(calculateTotal(order.getItems()));
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return orderRepository.findById(id)
                .map(OrderResponse::from) // items are lazy-loaded here, inside the transaction
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(OrderResponse::from)
                .toList();
    }

    /** Two lines for the same product ({1 x2}, {1 x3}) become one ({1 x5}) before the stock check. */
    private static Map<Long, Integer> mergeQuantitiesByProduct(List<OrderItemRequest> items) {
        Map<Long, Integer> merged = new LinkedHashMap<>(); // keeps the request order
        for (OrderItemRequest item : items) {
            merged.merge(item.productId(), item.quantity(), Integer::sum);
        }
        return merged;
    }

    private static BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
