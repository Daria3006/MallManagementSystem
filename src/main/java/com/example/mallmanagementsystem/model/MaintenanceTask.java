package com.example.mallmanagementsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "maintenanceTasks")
public class MaintenanceTask {
    @Id
    @NotBlank(message = "MaintenanceTask ID is required")
    private String id;
    @NotBlank(message = "Description is required")
    @Size(min = 2, max = 100, message = "Description must be between 2 and 100")
    private String description;
    @NotBlank(message = "Floor ID is required")
    @Column(name = "floor_id")
    private String floorId;
    @NotNull(message = "MaintenanceTask Status is required")
    @Enumerated(EnumType.STRING)
    private MaintenanceTaskStatus status;
    @NotBlank(message = "AssignmentId is required")
    @Column(name = "assignment_id", unique = true)
    private String assignmentId;


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", referencedColumnName = "assignment_id", insertable = false, updatable = false)
    @JsonIgnore
    private StaffAssignment staffAssignment;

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
