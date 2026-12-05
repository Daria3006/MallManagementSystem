package com.example.mallmanagementsystem.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="maintenanceStaff")
public class MaintenanceStaff extends Staff{
    @OneToMany(fetch = FetchType.EAGER)
    @JoinColumn(name = "maintenanceStaff_id", insertable = false, updatable = false)
    private List<StaffAssignment> assignments = new ArrayList<>();
    private MaintenanceStaffType type;

    public MaintenanceStaff() {
    }

    public MaintenanceStaff(String id, String name, List<StaffAssignment> assignments, MaintenanceStaffType type) {
        super(id, name);
        if (assignments != null) {
            this.assignments = assignments;
        }
        this.type = type;
    }

    public List<StaffAssignment> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<StaffAssignment> assignments) {
        this.assignments = assignments;
    }

    public void addAssignment(StaffAssignment staffAssignment) {
        this.assignments.add(staffAssignment);
    }

    public void deleteAssignment(StaffAssignment staffAssignment) {
        this.assignments.remove(staffAssignment);
    }

    public MaintenanceStaffType getType() {
        return type;
    }

    public void setType(MaintenanceStaffType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "MaintenanceStaff{" +
                "assignments=" + assignments +
                ", type='" + type + '\'' +
                ", id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                '}';
    }
}
