package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "staff_assignments")
public class StaffAssignment {
    @Id
    @NotBlank(message = "ID is required")
    @Column(name = "assignment_id")
    private String id;
    @NotBlank(message = "Staff ID is required")
    @Column(name = "maintenance_staff_id")
    private String staffId;
    @NotNull(message = "Shift is required")
    @Enumerated(EnumType.STRING)
    private StaffAssignmentShift shift;


    public StaffAssignment() {
    }

    public StaffAssignment(String id, String staffId, StaffAssignmentShift shift) {
        this.id = id;
        this.staffId = staffId;
        this.shift = shift;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public StaffAssignmentShift getShift() {
        return shift;
    }

    public void setShift(StaffAssignmentShift shift) {
        this.shift = shift;
    }

    @Override
    public String toString() {
        return "StaffAssignment{" +
                "id='" + id + '\'' +
                ", staffId='" + staffId + '\'' +
                ", shift='" + shift + '\'' +
                '}';
    }
}
