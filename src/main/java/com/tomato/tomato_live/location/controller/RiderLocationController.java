
package com.tomato.tomato_live.location.controller;

import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.location.dto.RiderLocationRequest;
import com.tomato.tomato_live.location.dto.RiderLocationResponse;
import com.tomato.tomato_live.location.service.RiderLocationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/riders")
@RequiredArgsConstructor
public class RiderLocationController {

    private final RiderLocationService riderLocationService;


    @PostMapping("/{id}/location")
    public ResponseEntity<RiderLocationResponse> updateLocation(

            @PathVariable("id")
            UUID riderId,

            @Valid
            @RequestBody
            RiderLocationRequest request

    ) {

        RiderLocationResponse response =
                riderLocationService.updateLocation(
                        riderId,
                        request
                );


        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(response);
    }
}
