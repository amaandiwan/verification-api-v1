package com.bank.verification.repository;

import com.bank.verification.entity.CustomerOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerOtpRepository extends JpaRepository<CustomerOtp, Long> {

    Optional<CustomerOtp> findByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);
}
