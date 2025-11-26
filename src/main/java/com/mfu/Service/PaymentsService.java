package com.mfu.Service;

import java.net.InetAddress;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.mfu.Entity.Payments;
import com.mfu.Repository.PaymentRepository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class PaymentsService implements IPaymentsService {

    private static final Logger logger = LogManager.getLogger(PaymentsService.class);

    @Autowired
    private PaymentRepository payRepo;

    // save payments details
    @Override
    public Payments savePayments(Payments pay) {

        logger.info("Saving new payment...");

        try {
            String systemName = InetAddress.getLocalHost().getHostName();
            pay.setSystemUser(systemName);
            logger.debug("System User detected: {}", systemName);
        } catch (Exception e) {
            logger.error("Failed to get system hostname. Setting systemUser=Unknown-System", e);
            pay.setSystemUser("Unknown-System");
        }

        Long random = new Random().nextLong(100000);
        pay.setTransaction_id(random);

        logger.info("Generated Transaction ID: {}", random);

        Payments savedPayment = payRepo.save(pay);

        logger.info("Payment saved successfully with ID: {}", savedPayment.getPaymentId());

        return savedPayment;
    }

    // get all payments details
    @Override
    public Page<Payments> getAllPaymentsData(Pageable pageable) {

        logger.info("Fetching paginated payment records...");

        return payRepo.findAll(pageable);
    }

    // get all payments details (list)
    @Override
    public List<Payments> getAllPaymentsData() {

        logger.info("Fetching all payment records without pagination...");

        return payRepo.findAll();
    }

    // get payment details by id
    @Override
    public Payments getPaymentById(Long pid) {

        logger.info("Fetching payment by ID: {}", pid);

        return payRepo.findById(pid)
                .orElseThrow(() -> {
                    logger.error("No payment found with ID: {}", pid);
                    return new IllegalArgumentException("No data found");
                });
    }

    // update payment details
    @Override
    public String updatePayment(Payments payment) {

        logger.info("Updating payment with ID: {}", payment.getPaymentId());

        payRepo.save(payment);

        logger.info("Payment updated successfully.");

        return "Payment Details are saved successfully!";
    }

    /************************ Filter Payments ********************/
    @Override
    @Cacheable(value = "paymentCache", key = "'search_' + #keyword")
    public Page<Payments> searchBookings(String keyword, Pageable pageable) {

        logger.info("Searching payments using keyword: {}", keyword);

        return payRepo.searchByKeyword(keyword, pageable);
    }
}
