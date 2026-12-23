package com.scoopsmart.dto;

import com.scoopsmart.model.CustomerOrder;

public record OrderResponse(Long id, int total, long createdAt, String items,
        int status, String customerName, String address, String phone, String courier) {
    public static OrderResponse from(CustomerOrder o) {
        return new OrderResponse(o.getId(), o.getTotal(), o.getCreatedAt(), o.getItems(),
                o.getStatus(), o.getCustomerName(), o.getAddress(), o.getPhone(), o.getCourier());
    }
}
