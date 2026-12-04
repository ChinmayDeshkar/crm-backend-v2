package com.deshkar.service.impl;

import com.deshkar.code.entity.CodeType;
import com.deshkar.code.service.CodeService;
import com.deshkar.dto.AddPurchaseDto;
import com.deshkar.model.Customer;
import com.deshkar.model.Sales;
import com.deshkar.repo.SalesRepo;
import com.deshkar.repo.CustomerRepo;
import com.deshkar.service.CustomerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@AllArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final SalesRepo purchaseRepo;
    private final CodeService codeService;

    public boolean customerExists(String phoneNumber) {
        return customerRepo.findByPhoneNumber(phoneNumber).isPresent();
    }

    @Override
    public Sales addPurchase(AddPurchaseDto payload) {
        String phone = payload.getPhoneNumber();

        Customer customer = customerRepo.findByPhoneNumber(phone)
                .orElseGet(() -> {
                    Customer newCust = new Customer();
                    newCust.setCustomerName(payload.getCustomerName());
                    newCust.setEmail(payload.getEmail());
                    newCust.setPhoneNumber(phone);
                    newCust.setAddress(payload.getAddress());
                    return customerRepo.save(newCust);
                });

        Sales purchase = new Sales();
        purchase.setCustomer(customer);
        purchase.setPrice(payload.getPrice());
        purchase.setPaymentMethod(codeService.getCode(payload.getPaymentMethod(), CodeType.PAYMENT_METHOD).getId());
        purchase.setPaymentStatus((codeService.getCode(payload.getPaymentStatus(), CodeType.PAYMENT_STATUS).getId()));
        purchase.setBalance(payload.getBalance());
        purchase.setRemarks(payload.getRemarks());

        return purchaseRepo.save(purchase);
    }

    @Override
    public ResponseEntity<?> customerDetails(String phoneNumber) {
        log.debug("Customer exists, getting details...");
        Customer customer = customerRepo.findByPhoneNumber(phoneNumber).orElseThrow(() -> new RuntimeException("Customer doesn't exists"));
        return ResponseEntity.ok(Map.of(
                "exists", true,
                "id", customer.getId(),
                "customerName", customer.getCustomerName(),
                "email", customer.getEmail(),
                "phoneNumber", customer.getPhoneNumber(),
                "address", customer.getAddress(),
                "purchaseCount", customer.getPurchaseCount()
        ));
    }
}
