package com.example.webwork.order.entity;

import java.util.Arrays;

public enum OrderStatus {

    PENDING_RECEIVE("待接单"),
    RECEIVED("已收件"),
    PENDING_ASSIGN("待派单"),
    REPAIRING("维修中"),
    PENDING_QC("待质检"),
    PENDING_PAYMENT("待返款"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public String getCode() {
        return name();
    }

    public static OrderStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(status -> status.name().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知工单状态：" + code));
    }

    public static String labelOf(String code) {
        try {
            return fromCode(code).getLabel();
        } catch (IllegalArgumentException ex) {
            return code;
        }
    }
}
