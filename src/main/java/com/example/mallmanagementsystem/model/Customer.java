package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    private String id;
    private String name;
    private String currency;
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    private List<Purchase> purchases=new ArrayList<>();

    private String email;

    public Customer() {
    }

    public Customer(String id, List<Purchase> purchases, String currency, String name, String email) {
        this.id = id;
        if(purchases!=null){
            this.purchases = purchases;
        }
        this.currency = currency;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Purchase> getPurchases() {
        return purchases;
    }

    public void setPurchases(List<Purchase> purchases) {
        if(purchases!=null){
        this.purchases = purchases;}
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", currency='" + currency + '\'' +
                ", purchases=" + purchases +
                ", email='" + email + '\'' +
                '}';
    }
}
