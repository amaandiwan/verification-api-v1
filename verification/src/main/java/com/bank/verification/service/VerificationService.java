package com.bank.verification.service;

import com.bank.verification.client.CustomerClient;
import com.bank.verification.entity.CustomerOtp;
import com.bank.verification.model.CustomerDto;
import com.bank.verification.repository.CustomerOtpRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class VerificationService {

	@Autowired
    CustomerClient customerClient;
	@Autowired
    CustomerOtpRepository customerOtpRepository;
	@Autowired
    JavaMailSender mailSender;
	@Autowired
    SpringTemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${verification-api.otp.valid.minutes}")
    private int otpValidMinutes;

    public String requestOtp(String customerId) throws MessagingException {
        CustomerDto customer = customerClient.getCustomerById(customerId);
        if (customer == null || customer.getEmail() == null || customer.getEmail().isBlank()) {
            throw new IllegalArgumentException("Customer email not found");
        }

        String otp = generateOtp();

        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(otpValidMinutes);

        customerOtpRepository.findByCustomerId(customerId)
                .ifPresent(customerOtpRepository::delete);

        CustomerOtp customerOtp = new CustomerOtp();
        customerOtp.setCustomerId(customerId);
        customerOtp.setOtp(otp);
        customerOtp.setExpiryTime(expiryTime);
        customerOtpRepository.save(customerOtp);

        sendOtpEmail(customer.getEmail(), otp);

        return maskEmail(customer.getEmail());
    }

    private String generateOtp() {
        Random random = new Random();
        int number = 100000 + random.nextInt(900000);
        return String.valueOf(number);
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex < 4) {
            return "xxxx" + email.substring(atIndex);
        } else {
            return email.substring(0, 4) + "xxxx" + email.substring(atIndex);
        }
    }

    private void sendOtpEmail(String toEmail, String otp) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        Context context = new Context();
        context.setVariable("otp", otp);

        String htmlContent = templateEngine.process("otp_email.html", context);

        helper.setText(htmlContent, true);
        helper.setTo(toEmail);
        helper.setFrom(fromEmail);
        helper.setSubject("DFCL Bank | Your One Time Password (OTP) for verification");
        mailSender.send(mimeMessage);
    }

    public boolean verifyOtp(String customerId, String token) {
        CustomerOtp customerOtp = customerOtpRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("OTP not found"));

        if (customerOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            customerOtpRepository.delete(customerOtp);
            throw new IllegalArgumentException("OTP expired");
        }

        if (!customerOtp.getOtp().equals(token)) {
            return false;
        }

        customerOtpRepository.delete(customerOtp);
        return true;
    }
}
