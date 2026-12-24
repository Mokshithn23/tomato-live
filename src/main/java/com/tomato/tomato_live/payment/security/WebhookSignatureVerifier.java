
package com.tomato.tomato_live.payment.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import com.tomato.tomato_live.common.exception.InvalidSignatureException;
import com.tomato.tomato_live.config.PaymentProperties;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class WebhookSignatureVerifier {

    private static final String HMAC_ALGORITHM =
            "HmacSHA256";

    private static final int MAX_HEADER_LENGTH = 512;

    private final PaymentProperties paymentProperties;


    public VerifiedWebhook verify(
            String signatureHeader,
            byte[] rawBody
    ) {

        // Step 1: Validate inputs

        if (signatureHeader == null
                || signatureHeader.isBlank()
                || signatureHeader.length() > MAX_HEADER_LENGTH
                || rawBody == null
                || rawBody.length == 0) {

            throw invalidSignature();
        }


        // Step 2: Parse signature header

        SignatureParts parts =
                parseSignatureHeader(signatureHeader);


        // Step 3: Validate timestamp

        Instant signatureTimestamp =
                validateTimestamp(parts.timestamp());


        // Step 4: Generate expected signature

        byte[] expectedSignature =
                calculateSignature(
                        parts.timestamp(),
                        rawBody
                );


        // Step 5: Decode received signature

        byte[] receivedSignature;

        try {

            receivedSignature =
                    HexFormat.of().parseHex(
                            parts.signature()
                    );

        } catch (IllegalArgumentException exception) {

            throw invalidSignature();
        }


        // Step 6: Constant-time comparison

        if (!MessageDigest.isEqual(
                expectedSignature,
                receivedSignature
        )) {

            throw invalidSignature();
        }


        // Step 7: Return verified timestamp

        return new VerifiedWebhook(signatureTimestamp);
    }


    private SignatureParts parseSignatureHeader(
            String signatureHeader
    ) {

        String timestamp = null;

        String signature = null;


        String[] components =
                signatureHeader.split(",", -1);


        for (String component : components) {

            String[] pair =
                    component.trim().split("=", 2);


            if (pair.length != 2) {

                throw invalidSignature();
            }


            String key = pair[0];

            String value = pair[1];


            switch (key) {

                case "t" -> {

                    if (timestamp != null) {

                        throw invalidSignature();
                    }

                    timestamp = value;
                }

                case "v1" -> {

                    if (signature != null) {

                        throw invalidSignature();
                    }

                    signature = value;
                }

                default -> throw invalidSignature();
            }
        }


        if (timestamp == null
                || !timestamp.matches("[0-9]{1,19}")
                || signature == null
                || !signature.matches("[a-fA-F0-9]{64}")) {

            throw invalidSignature();
        }


        return new SignatureParts(
                timestamp,
                signature
        );
    }


    private Instant validateTimestamp(
            String timestamp
    ) {

        long epochSeconds;

        try {

            epochSeconds = Long.parseLong(timestamp);

        } catch (NumberFormatException exception) {

            throw invalidSignature();
        }


        long now = Instant.now().getEpochSecond();

        long tolerance =
                paymentProperties.signatureToleranceSeconds();


        // Reject timestamps outside the permitted window

        if (epochSeconds < now - tolerance
                || epochSeconds > now + tolerance) {

            throw invalidSignature();
        }


        return Instant.ofEpochSecond(epochSeconds);
    }


    private byte[] calculateSignature(
            String timestamp,
            byte[] rawBody
    ) {

        try {

            Mac mac = Mac.getInstance(HMAC_ALGORITHM);


            SecretKeySpec secretKey = new SecretKeySpec(

                    paymentProperties.webhookSecret()
                            .getBytes(StandardCharsets.UTF_8),

                    HMAC_ALGORITHM
            );


            mac.init(secretKey);


            // Sign the timestamp and separator first

            mac.update(
                    (timestamp + ".")
                            .getBytes(StandardCharsets.UTF_8)
            );


            // Sign the original request body

            return mac.doFinal(rawBody);


        } catch (GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Unable to initialize webhook verification",
                    exception
            );
        }
    }


    private InvalidSignatureException invalidSignature() {

        return new InvalidSignatureException(
                "Webhook signature verification failed"
        );
    }


    private record SignatureParts(

            String timestamp,

            String signature

    ) {
    }
}
