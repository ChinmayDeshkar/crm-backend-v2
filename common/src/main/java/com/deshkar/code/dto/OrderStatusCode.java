package com.deshkar.code.dto;

import java.util.List;

public class OrderStatusCode {
    public final static String CREATED = "CREATED";
    public final static String PROCESSING = "PROCESSING";
    public final static String HOLD = "HOLD";
    public final static String READY = "READY";
    public final static String COMPLETED = "COMPLETED";
    public final static String DELIVERED = "DELIVERED";
    public final static String CANCELLED = "CANCELLED";

    public static List<String> values(){
        return List.of(CREATED, PROCESSING, HOLD, READY, COMPLETED, DELIVERED, CANCELLED);
    }
}
