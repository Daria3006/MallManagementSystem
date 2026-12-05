package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;

@Entity
@Table(name="maintenanceTasks")
public class MaintenanceTask {
    @Id
    private String id;
    private String description;
    @Column(name = "floor_id")
    private String floorId;
    private MaintenanceTaskStatus status;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maintenanceTask_id", insertable = false, updatable = false)
    private String assignmentId;

    public MaintenanceTask() {
    }

    public MaintenanceTask(String id, String description, String floorId, MaintenanceTaskStatus status, String assignmentId) {
        this.id = id;
        this.description = description;
        this.floorId = floorId;
        this.status = status;
        this.assignmentId = assignmentId;
    }

    public String getFloorId() {
        return floorId;
    }

    public void setFloorId(String floorId) {
        this.floorId = floorId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MaintenanceTaskStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceTaskStatus status) {
        this.status = status;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    @Override
    public String toString() {
        return "MaintenanceTask{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", assignmentId='" + assignmentId + '\'' +
                '}';
    }
}
