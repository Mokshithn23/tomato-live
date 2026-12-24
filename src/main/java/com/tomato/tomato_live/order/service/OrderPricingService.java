
package com.tomato.tomato_live.order.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.order.dto.OrderItemRequest;

@Service
public class OrderPricingService {

    private static final BigDecimal MAX_ORDER_TOTAL =
            new BigDecimal("9999999999.99");


    public BigDecimal calculateSubtotal(
            BigDecimal unitPrice,
            int quantity
    ) {

        return unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.UNNECESSARY);
    }


    public BigDecimal calculateTotal(
            List<OrderItemRequest> items
    ) {

        BigDecimal total = BigDecimal.ZERO.setScale(2);

        for (OrderItemRequest item : items) {

            BigDecimal subtotal = calculateSubtotal(
                    item.unitPrice(),
                    item.quantity()
            );

            if (subtotal.compareTo(MAX_ORDER_TOTAL) > 0) {

                throw new BadRequestException(
                        "Item subtotal exceeds the allowed limit"
                );
            }

            total = total.add(subtotal);
        }

        if (total.compareTo(MAX_ORDER_TOTAL) > 0) {

            throw new BadRequestException(
                    "Order total exceeds the allowed limit"
            );
        }

        return total;
    }
}
