
package com.tomato.tomato_live.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.auth.entity.Role;

import java.util.UUID;

public record LoginResponse(

        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        long expiresIn,

        @JsonProperty("user_id")
        UUID userId,

        String email,

        Role role

) {
    @Override
    public String toString() {
        return "LoginResponse[userId=" + userId
                + ", role=" + role
                + ", accessToken=REDACTED]";
    }
}
