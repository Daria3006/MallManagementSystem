package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.MaintenanceTask;
import com.example.mallmanagementsystem.model.StaffAssignment;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaintenanceTaskStaffAssignmentService {
    private final MaintenanceService maintenanceService;
    private final StaffService staffService;

    public MaintenanceTaskStaffAssignmentService(MaintenanceService maintenanceService, StaffService staffService) {
        this.maintenanceService = maintenanceService;
        this.staffService = staffService;
    }

    private void validateIdNotBlank(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("StaffAssignment ID must not be blank.");
        }
    }

    public StaffAssignment getStaffAssignmentById(String id) {
        validateIdNotBlank(id);
        return staffService.findStaffAssignmentById(id);
    }

    public void deleteStaffAssignment(String id) {
        validateIdNotBlank(id);
        StaffAssignment staffAssignment = staffService.findStaffAssignmentById(id);
        if (isStaffAssignmentUsed(staffAssignment.getId())) {
            throw new IllegalStateException("Cannot delete: StaffAssignment with ID " + id + " is used.");
        }
        staffService.deleteStaffAssignment(staffAssignment.getId());
    }

    public List<String> getStaffAssignmentAllIds() {
        return staffService.getStaffAssignmentAllIds();
    }

    public boolean isStaffAssignmentUsed(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        for (MaintenanceTask maintenanceTask : maintenanceService.findAllMaintenanceTask()) {
            if (id.equals(maintenanceTask.getAssignmentId())) {
                return true;
            }
        }
        return false;
    }
}