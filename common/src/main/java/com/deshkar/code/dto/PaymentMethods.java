package com.deshkar.code.dto;

import java.util.List;

public class PaymentMethods {

    private final String CARD = "CARD";
    private final String UPI = "UPI";
    private final String CASH = "CASH";

    public static List<String> values() {
        return List.of("CARD", "UPI", "CASH");
    }
}
