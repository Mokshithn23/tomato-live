
package com.tomato.tomato_live.order.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.OrderCreationResult;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.dto.OrderStatusHistoryResponse;
import com.tomato.tomato_live.order.dto.UpdateOrderStatusRequest;
import com.tomato.tomato_live.order.service.OrderIdempotencyService;
import com.tomato.tomato_live.order.service.OrderQueryService;
import com.tomato.tomato_live.order.service.OrderStatusService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderQueryService orderQueryService;

    private final OrderIdempotencyService
            orderIdempotencyService;

     private final OrderStatusService orderStatusService;


        @PostMapping("/{id}/status")
        public ResponseEntity<OrderResponse> updateOrderStatus(

                @PathVariable("id")
                UUID orderId,

                @Valid @RequestBody
                UpdateOrderStatusRequest request

        ) {

        OrderResponse response =
                orderStatusService.updateStatus(
                        orderId,
                        request
                );


        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(response);
        }


    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(

            @RequestHeader("Idempotency-Key")
            String idempotencyKey,

            @Valid @RequestBody
            CreateOrderRequest request

    ) {

        OrderCreationResult result =
                orderIdempotencyService.createOrder(
                        request,
                        idempotencyKey
                );


        if (result.replayed()) {

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(result.order());
        }


        URI location = URI.create(
                "/api/orders/" + result.order().id()
        );


        return ResponseEntity.created(location)
                .cacheControl(CacheControl.noStore())
                .body(result.order());
    }


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(

            @PathVariable("id") UUID orderId

    ) {

        OrderResponse response =
                orderQueryService.getOrderById(orderId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    @GetMapping("/{id}/history")
    public ResponseEntity<List<OrderStatusHistoryResponse>>
            getOrderHistory(

            @PathVariable("id") UUID orderId

    ) {

        List<OrderStatusHistoryResponse> response =
                orderQueryService.getOrderHistory(orderId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}
