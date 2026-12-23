
package com.tomato.tomato_live.eval.dto;

import java.util.UUID;

public record EvalRiderResponse(

        UUID id,

        String token,

        int capacity

) {
    @Override
    public String toString() {
        return "EvalRiderResponse[id=" + id
                + ", capacity=" + capacity
                + ", token=REDACTED]";
    }
}
