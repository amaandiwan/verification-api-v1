package com.bank.verification.model;

import lombok.Data;

@Data
public class RequestOtp {
    private String customerId;

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
}
