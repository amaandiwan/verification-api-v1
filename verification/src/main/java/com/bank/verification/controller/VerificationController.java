package com.bank.verification.controller;

import com.bank.verification.model.RequestOtp;
import com.bank.verification.model.VerifyOtp;
import com.bank.verification.service.VerificationService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/bank/verification")
@RequiredArgsConstructor
@Validated
public class VerificationController {

	@Autowired
	VerificationService verificationService;

    @PostMapping("/requestOtp")
    public ResponseEntity<Map<String, String>> requestOtp(@RequestBody RequestOtp request) throws MessagingException {
        String maskedEmail = verificationService.requestOtp(request.getCustomerId());
        return ResponseEntity.ok(Map.of("message", "OTP sent to email id: " + maskedEmail));
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<Map<String, String>> verifyOtp(@RequestBody VerifyOtp request) {
        boolean isValid = verificationService.verifyOtp(request.getCustomerId(), request.getToken());
        if (isValid) {
            return ResponseEntity.ok(Map.of("message", "OTP verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid OTP"));
        }
    }
}
