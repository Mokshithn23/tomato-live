
package com.tomato.tomato_live.order.service;

import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.OrderItemRequest;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigDecimal;
import java.util.HexFormat;

@Service
public class OrderRequestHashService {

    public String generateHash(CreateOrderRequest request) {

        StringBuilder canonical = new StringBuilder();

        append(canonical, request.restaurantId().toString());

        append(canonical, request.deliveryAddress().trim());

        append(canonical,
                normalize(request.deliveryLatitude()));

        append(canonical,
                normalize(request.deliveryLongitude()));

        append(canonical,
                String.valueOf(request.items().size()));

        for (OrderItemRequest item : request.items()) {

            append(canonical, item.itemName().trim());

            append(canonical,
                    String.valueOf(item.quantity()));

            append(canonical,
                    normalize(item.unitPrice()));
        }

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    canonical.toString()
                            .getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }


    private String normalize(BigDecimal value) {

        return value.stripTrailingZeros()
                .toPlainString();
    }


    private void append(
            StringBuilder builder,
            String value
    ) {

        builder.append(value.length())
                .append(':')
                .append(value)
                .append(';');
    }
}
