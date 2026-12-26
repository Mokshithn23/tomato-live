
package com.tomato.tomato_live.admin.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateActiveStatusRequest(

        @NotNull(message = "Active status is required")
        Boolean active

) {
}
