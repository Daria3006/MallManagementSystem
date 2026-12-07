package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "malls")
public class Mall {
    @Id
    @NotBlank(message = "Mall ID is required")
    private String id;
    @NotBlank(message = "Mall name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    @NotBlank(message = "City is required")
    @Size(min = 2, max = 100, message = "City must be between 2 and 100 characters")
    private String city;
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "mall_id", insertable = false, updatable = false)
    private List<Floor> floors = new ArrayList<>();

    @NotBlank(message = "Street is required")
    @Size(min = 2, max = 100, message = "Street must be between 2 and 100 characters")
    private String street;
    @Positive(message = "Street number must be greater than 0")
    private int number;

    public Mall() {
    }

    public Mall(String id, String name, String city, List<Floor> floors, String street, int number) {
        this.id = id;
        this.name = name;
        this.city = city;
        if (floors != null) {
            this.floors = floors;
        }
        this.street = street;
        this.number = number;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public void setFloors(List<Floor> floors) {
        if (floors != null) {
            this.floors = floors;
        }
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    @Override
    public String toString() {
        return "Mall{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", city='" + city + '\'' +
                ", floors=" + floors +
                ", street='" + street + '\'' +
                ", number=" + number +
                '}';
    }
}
