package id.ac.ui.cs.advprog.eshop.service;

import id.ac.ui.cs.advprog.eshop.model.Order;
import id.ac.ui.cs.advprog.eshop.model.Payment;
import id.ac.ui.cs.advprog.eshop.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final String VOUCHER_CODE = "VOUCHER_CODE";
    private static final String CASH_ON_DELIVERY = "CASH_ON_DELIVERY";
    private static final String SUCCESS = "SUCCESS";
    private static final String REJECTED = "REJECTED";
    private static final String FAILED = "FAILED";

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public Payment addPayment(Order order, String method, Map<String, String> paymentData) {
        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
        payment.setOrder(order);
        payment.setMethod(method);
        payment.setPaymentData(paymentData);

        if (VOUCHER_CODE.equals(method)) {
            String voucherCode = paymentData.get("voucherCode");
            payment.setStatus(isValidVoucherCode(voucherCode) ? SUCCESS : REJECTED);
        } else if (CASH_ON_DELIVERY.equals(method)) {
            String address = paymentData.get("address");
            String deliveryFee = paymentData.get("deliveryFee");
            payment.setStatus(isValidCashOnDelivery(address, deliveryFee) ? SUCCESS : REJECTED);
        } else {
            payment.setStatus(REJECTED);
        }

        synchronizeOrderStatus(payment);
        return paymentRepository.save(payment);
    }

    @Override
    public Payment setStatus(Payment payment, String status) {
        payment.setStatus(status);
        synchronizeOrderStatus(payment);
        return paymentRepository.save(payment);
    }

    @Override
    public Payment getPayment(String paymentId) {
        return paymentRepository.findById(paymentId);
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    private void synchronizeOrderStatus(Payment payment) {
        if (payment.getOrder() == null) {
            return;
        }

        if (SUCCESS.equals(payment.getStatus())) {
            payment.getOrder().setStatus(SUCCESS);
        } else if (REJECTED.equals(payment.getStatus())) {
            payment.getOrder().setStatus(FAILED);
        }
    }

    private boolean isValidVoucherCode(String voucherCode) {
        if (voucherCode == null) {
            return false;
        }

        if (voucherCode.length() != 16) {
            return false;
        }

        if (!voucherCode.startsWith("ESHOP")) {
            return false;
        }

        int digitCount = 0;
        for (char c : voucherCode.toCharArray()) {
            if (Character.isDigit(c)) {
                digitCount++;
            }
        }

        return digitCount == 8;
    }

    private boolean isValidCashOnDelivery(String address, String deliveryFee) {
        return isNotBlank(address) && isNotBlank(deliveryFee);
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isEmpty();
    }
}