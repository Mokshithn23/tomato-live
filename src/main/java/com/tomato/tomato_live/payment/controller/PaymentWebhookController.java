
package com.tomato.tomato_live.payment.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tomato.tomato_live.payment.dto.PaymentWebhookResponse;
import com.tomato.tomato_live.payment.service.PaymentWebhookService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentWebhookService
            paymentWebhookService;


    @PostMapping(
            value = "/webhook",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PaymentWebhookResponse> handleWebhook(

            @RequestHeader(
                    value = "X-Signature",
                    required = false
            )
            String signatureHeader,

            @RequestBody(required = false)
            byte[] rawBody

    ) {

        PaymentWebhookResponse response =
                paymentWebhookService.handleWebhook(
                        signatureHeader,
                        rawBody
                );


        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(response);
    }
}
