
package com.tomato.tomato_live.payment.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;


    @Transactional(propagation = Propagation.MANDATORY)
    public Payment createPendingPayment(Order order) {

        Payment payment = new Payment();

        payment.setOrder(order);

        payment.setProvider("MOCK");

        payment.setAmount(order.getTotal());

        payment.setCurrency("INR");

        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }


    @Transactional(readOnly = true)
    public PaymentStatus getPaymentStatus(UUID orderId) {

        return paymentRepository.findByOrder_Id(orderId)

                .map(Payment::getStatus)

                .orElseThrow(() ->
                        new IllegalStateException(
                                "Payment record missing for order"
                        )
                );
    }
}
