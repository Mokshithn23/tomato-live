
package com.tomato.tomato_live.payment.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

@Service
public class PaymentPayloadHashService {

    public String generateHash(byte[] rawBody) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");


            byte[] hash = digest.digest(rawBody);


            return HexFormat.of().formatHex(hash);


        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "Unable to calculate payment payload hash",
                    exception
            );
        }
    }
}
