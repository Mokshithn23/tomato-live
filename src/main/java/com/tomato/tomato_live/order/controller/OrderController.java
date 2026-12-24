
package com.tomato.tomato_live.order.controller;

import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.dto.OrderStatusHistoryResponse;

import com.tomato.tomato_live.order.service.OrderQueryService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderQueryService orderQueryService;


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
