
package com.tomato.tomato_live.tracking.controller;

import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.tracking.dto.TrackingResponse;
import com.tomato.tomato_live.tracking.service.TrackingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;


    @GetMapping("/{id}/track")
    public ResponseEntity<TrackingResponse> trackOrder(
            @PathVariable("id") UUID orderId
    ) {

        TrackingResponse response =
                trackingService.trackOrder(orderId);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}
