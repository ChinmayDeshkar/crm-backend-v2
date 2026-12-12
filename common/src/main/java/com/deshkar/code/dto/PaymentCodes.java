package com.deshkar.code.dto;

import java.util.List;

public class PaymentCodes {

    public final static String PENDING = "PENDING";
    public final static String PAID = "PAID";

    public static List<String> values(){
        return List.of(PENDING, PAID);
    }
}
