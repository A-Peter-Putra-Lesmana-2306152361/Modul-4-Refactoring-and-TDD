package id.ac.ui.cs.advprog.eshop.repository;

import id.ac.ui.cs.advprog.eshop.model.Payment;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PaymentRepository {
    private final List<Payment> paymentData = new ArrayList<>();

    public Payment save(Payment payment) {
        Payment existingPayment = findById(payment.getId());

        if (existingPayment == null) {
            paymentData.add(payment);
        } else {
            int index = paymentData.indexOf(existingPayment);
            paymentData.set(index, payment);
        }

        return payment;
    }

    public Payment findById(String paymentId) {
        for (Payment payment : paymentData) {
            if (payment.getId() != null && payment.getId().equals(paymentId)) {
                return payment;
            }
        }
        return null;
    }

    public List<Payment> findAll() {
        return new ArrayList<>(paymentData);
    }
}