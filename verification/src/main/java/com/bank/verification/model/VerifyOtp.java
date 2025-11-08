package com.bank.verification.model;

import lombok.Data;

@Data
public class VerifyOtp {
   
    public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	private String customerId;
    private String token;
}
