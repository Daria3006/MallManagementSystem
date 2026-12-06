package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "floors")
public class Floor {
    @Id
    @NotBlank(message = "Floor ID is required")
    private String id;
    @PositiveOrZero(message = "Floor number must be 0 or greater")
    private int number;
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "floor_id", insertable = false, updatable = false)
    private List<Shop> shops = new ArrayList<>();
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "floor_id", insertable = false, updatable = false)
    private List<MaintenanceTask> tasks = new ArrayList<>();
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "floor_id", insertable = false, updatable = false)
    private List<ElectricalAsset> electricals = new ArrayList<>();

    public Floor() {
    }

    public Floor(String id, int number, List<Shop> shops, List<MaintenanceTask> tasks, List<ElectricalAsset> electricals) {
        this.id = id;
        this.number = number;
        if (shops != null) {
            this.shops = shops;
        }
        if (tasks != null) {
            this.tasks = tasks;
        }
        if (electricals != null) {
            this.electricals = electricals;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public List<Shop> getShops() {
        return shops;
    }

    public void setShops(List<Shop> shops) {
        if (shops != null) {
            this.shops = shops;
        }
    }

    public List<MaintenanceTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<MaintenanceTask> tasks) {
        if (tasks != null) {
            this.tasks = tasks;
        }
    }

    public List<ElectricalAsset> getElectricals() {
        return electricals;
    }

    public void setElectricals(List<ElectricalAsset> electricals) {
        if (electricals != null) {
            this.electricals = electricals;
        }
    }

    @Override
    public String toString() {
        return "Floor{" +
                "id='" + id + '\'' +
                ", number=" + number +
                ", shops=" + shops +
                ", tasks=" + tasks +
                ", electricals=" + electricals +
                '}';
    }
}

