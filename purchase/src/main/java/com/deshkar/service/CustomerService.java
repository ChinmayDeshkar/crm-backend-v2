package com.deshkar.service;

import com.deshkar.dto.AddPurchaseDto;
import com.deshkar.model.Sales;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface CustomerService {
    boolean customerExists(String phoneNumber) ;
    Sales addPurchase(AddPurchaseDto payload) ;
    ResponseEntity<?> customerDetails(String phoneNumber);

}
