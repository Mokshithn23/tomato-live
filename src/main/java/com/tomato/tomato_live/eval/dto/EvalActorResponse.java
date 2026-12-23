
package com.tomato.tomato_live.eval.dto;

import java.util.UUID;

public record EvalActorResponse(

        UUID id,

        String token

) {
    @Override
    public String toString() {
        return "EvalActorResponse[id=" + id
                + ", token=REDACTED]";
    }
}
