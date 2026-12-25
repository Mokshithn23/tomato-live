
package com.tomato.tomato_live.dispatch.controller;

import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.dispatch.dto.RiderOffersResponse;
import com.tomato.tomato_live.dispatch.service.RiderOfferService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/riders")
@RequiredArgsConstructor
public class RiderOfferController {

    private final RiderOfferService riderOfferService;


    @GetMapping("/{id}/offers")
    public ResponseEntity<RiderOffersResponse> getOffers(
            @PathVariable("id") UUID riderId
    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(riderOfferService.getOffers(riderId));
    }
}
