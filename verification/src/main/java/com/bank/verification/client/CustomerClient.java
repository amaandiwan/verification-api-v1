package com.bank.verification.client;

import com.bank.verification.model.CustomerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-api", url = "${dependencies.customer.apiUrl}")
public interface CustomerClient {
    @GetMapping("/{customerId}")
    CustomerDto getCustomerById(@PathVariable("customerId") String customerId);
}
