
package com.tomato.tomato_live.eval.dto;

import java.util.List;

public record EvalActorsResponse(

        List<EvalRiderResponse> riders,

        List<EvalActorResponse> restaurants,

        List<EvalActorResponse> customers

) {
}
