package com.deshkar.dto;

import com.deshkar.model.Sales;
import com.deshkar.model.Products;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemDto {

    private Long itemId;
    private Sales purchase;
    private Products product;
    private Integer quantity;
    private Double itemPrice;
    private Double total;
}
