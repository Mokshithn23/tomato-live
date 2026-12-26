
package com.tomato.tomato_live.admin.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.tomato.tomato_live.admin.dto.AdminDashboardResponse;
import com.tomato.tomato_live.admin.dto.AdminOrderResponse;
import com.tomato.tomato_live.admin.dto.AdminRiderResponse;
import com.tomato.tomato_live.admin.dto.AdminRestaurantResponse;
import com.tomato.tomato_live.admin.dto.UpdateActiveStatusRequest;

import com.tomato.tomato_live.admin.service.AdminService;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.order.enums.OrderStatus;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;


    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse>
            getDashboard() {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminService.getDashboard());
    }


    @GetMapping("/orders")
    public ResponseEntity<Page<AdminOrderResponse>>
            getOrders(

            @RequestParam(required = false)
            OrderStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        Pageable pageable = createPageable(
                page,
                size,
                "createdAt"
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminService.getOrders(
                        status,
                        pageable
                ));
    }


    @GetMapping("/riders")
    public ResponseEntity<Page<AdminRiderResponse>>
            getRiders(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        Pageable pageable = createPageable(
                page,
                size,
                "id"
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminService.getRiders(pageable));
    }


    @GetMapping("/restaurants")
    public ResponseEntity<Page<AdminRestaurantResponse>>
            getRestaurants(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size

    ) {

        Pageable pageable = createPageable(
                page,
                size,
                "id"
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(adminService.getRestaurants(pageable));
    }


    @PatchMapping("/riders/{id}/status")
    public ResponseEntity<AdminRiderResponse>
            updateRiderStatus(

            @PathVariable("id")
            UUID riderId,

            @Valid
            @RequestBody
            UpdateActiveStatusRequest request

    ) {

        return ResponseEntity.ok(
                adminService.updateRiderStatus(
                        riderId,
                        request.active()
                )
        );
    }


    @PatchMapping("/restaurants/{id}/status")
    public ResponseEntity<AdminRestaurantResponse>
            updateRestaurantStatus(

            @PathVariable("id")
            UUID restaurantId,

            @Valid
            @RequestBody
            UpdateActiveStatusRequest request

    ) {

        return ResponseEntity.ok(
                adminService.updateRestaurantStatus(
                        restaurantId,
                        request.active()
                )
        );
    }


    private Pageable createPageable(
            int page,
            int size,
            String sortBy
    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new BadRequestException(
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }


        Sort sort = Sort.by(
                Sort.Direction.DESC,
                sortBy
        );

        if (!"id".equals(sortBy)) {

            sort = sort.and(
                    Sort.by(Sort.Direction.DESC, "id")
            );
        }

        return PageRequest.of(
                page,
                size,
                sort
        );
    }
}
