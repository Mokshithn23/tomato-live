
package com.tomato.tomato_live.order.dto;

public record OrderCreationResult(

        OrderResponse order,

        boolean replayed

) {
}
