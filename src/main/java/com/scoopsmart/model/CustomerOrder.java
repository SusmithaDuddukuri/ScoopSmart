package com.scoopsmart.model;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String customerName;
    private String phone;
    private String address;
    @Column(length = 2000)
    private String items;
    private int total;
    private long createdAt;
    private int status;
    private String courier;

    protected CustomerOrder() {}

    public CustomerOrder(String email, String customerName, String phone, String address, String items, int total) {
        this.email = email;
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.items = items;
        this.total = total;
        this.createdAt = System.currentTimeMillis();
    }

    public Long getId() { return id; }
    public int getStatus() { return status; }
    public void advance() { status = Math.min(status + 1, 3); }
    public String getCourier() { return courier; }
    public void assignCourier(String email) { courier = email; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCustomerName() { return customerName; }
    public String getAddress() { return address; }
    public String getItems() { return items; }
    public int getTotal() { return total; }
    public long getCreatedAt() { return createdAt; }
}
