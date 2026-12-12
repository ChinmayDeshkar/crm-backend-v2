package com.deshkar.dto;

import lombok.Data;
import lombok.ToString;

import java.util.List;

@Data
@ToString
public class AddSaleDto {

    private String customerName;
    private String email;
    private String address;
    private String phoneNumber;
    private List<SaleItemDto> items;
    private Double price;
    private String paymentMethod;
    private String paymentStatus;
    private Double advancePaid;
    private Double balance;
    private String remarks;
}
