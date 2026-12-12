package com.deshkar.service;

import com.deshkar.dto.AddSaleDto;
import com.deshkar.model.Customer;
import com.deshkar.model.Sales;

public interface CustomerService {
    boolean customerExists(String phoneNumber) ;
    Sales addPurchase(AddSaleDto payload) ;
    Customer customerDetails(String phoneNumber);

}
