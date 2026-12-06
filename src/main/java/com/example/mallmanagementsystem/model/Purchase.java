package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "purchases")
public class Purchase {
    @Id
    @NotBlank(message = "Purchase ID is required")
    private String id;
    @Column(name = "customer_id")
    @NotBlank(message = "Customer is required")
    private String customerId;
    @Column(name = "shop_id")
    @NotBlank(message = "Shop is required")
    private String shopId;
    @Positive(message = "Amount must be greater than 0")
    private double amount;
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    public Purchase() {
    }

    public Purchase(String id, String customerId, String shopId, double amount, PaymentMethod paymentMethod) {
        this.id = id;
        this.customerId = customerId;
        this.shopId = shopId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @Override
    public String toString() {
        return "Purchase{" +
                "id='" + id + '\'' +
                ", customerId='" + customerId + '\'' +
                ", shopId='" + shopId + '\'' +
                ", amount=" + amount +
                ", paymentMethod=" + paymentMethod +
                '}';
    }
}

