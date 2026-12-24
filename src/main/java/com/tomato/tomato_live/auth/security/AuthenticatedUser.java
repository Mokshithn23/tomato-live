
package com.tomato.tomato_live.auth.security;

import java.util.UUID;

import com.tomato.tomato_live.auth.entity.Role;

public record AuthenticatedUser(

        UUID userId,

        Role role

) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isCustomer() {
        return role == Role.CUSTOMER;
    }

    public boolean isRestaurant() {
        return role == Role.RESTAURANT;
    }

    public boolean isRider() {
        return role == Role.RIDER;
    }
}
