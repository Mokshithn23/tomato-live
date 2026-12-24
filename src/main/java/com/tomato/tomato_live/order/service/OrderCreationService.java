
package com.tomato.tomato_live.order.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.common.security.ActorAccessService;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.OrderItemRequest;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.entity.IdempotencyKey;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.mapper.OrderMapper;
import com.tomato.tomato_live.order.repository.IdempotencyKeyRepository;
import com.tomato.tomato_live.order.repository.OrderItemRepository;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.service.PaymentService;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderCreationService {

    private final ActorAccessService actorAccessService;

    private final RestaurantRepository restaurantRepository;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final OrderPricingService orderPricingService;

    private final OrderHistoryService orderHistoryService;

    private final OrderMapper orderMapper;

    private final IdempotencyKeyRepository idempotencyKeyRepository;

    private final PaymentService paymentService;
    
    
@Transactional(propagation = Propagation.REQUIRES_NEW)
public OrderResponse createOrder(
        CreateOrderRequest request,
        String idempotencyKey,
        String requestHash
) {

    Customer customer =
            actorAccessService.getCurrentCustomer();


    Restaurant restaurant = restaurantRepository
            .findByIdAndActiveTrue(request.restaurantId())
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Active restaurant not found"
                    )
            );


    BigDecimal total =
            orderPricingService.calculateTotal(
                    request.items()
            );


    Order order = new Order();

    order.setCustomer(customer);
    order.setRestaurant(restaurant);
    order.setStatus(OrderStatus.PLACED);
    order.setTotal(total);

    order.setDeliveryAddress(
            request.deliveryAddress().trim()
    );

    order.setDeliveryLatitude(
            request.deliveryLatitude().doubleValue()
    );

    order.setDeliveryLongitude(
            request.deliveryLongitude().doubleValue()
    );


    Order savedOrder = orderRepository.save(order);


    List<OrderItem> savedItems =
            saveOrderItems(savedOrder, request.items());


    orderHistoryService.recordStatusChange(
            savedOrder,
            null,
            OrderStatus.PLACED,
            customer.getUser(),
            "Order placed"
    );


    // Create the initial payment record

    Payment payment =
            paymentService.createPendingPayment(savedOrder);


    // Store the idempotency key

    IdempotencyKey keyRecord = new IdempotencyKey();

    keyRecord.setCustomer(customer);
    keyRecord.setIdempotencyKey(idempotencyKey);
    keyRecord.setRequestHash(requestHash);
    keyRecord.setOrder(savedOrder);

    idempotencyKeyRepository.saveAndFlush(keyRecord);


    // Return the actual payment status

    return orderMapper.toResponse(
            savedOrder,
            savedItems,
            payment.getStatus().name()
    );
}



    private List<OrderItem> saveOrderItems(
            Order order,
            List<OrderItemRequest> itemRequests
    ) {

        List<OrderItem> items = new ArrayList<>();

        for (OrderItemRequest request : itemRequests) {

            OrderItem item = new OrderItem();

            item.setOrder(order);

            item.setItemName(
                    request.itemName().trim()
            );

            item.setQuantity(
                    request.quantity()
            );

            item.setUnitPrice(
                    request.unitPrice()
            );

            items.add(item);
        }

        return orderItemRepository.saveAll(items);
    }
}
