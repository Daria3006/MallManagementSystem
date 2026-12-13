package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.MaintenanceTask;
import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.StaffAssignment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class MaintenanceTaskStaffAssignmentService {
    private final MaintenanceService maintenanceService;
    private final StaffService staffService;

    public MaintenanceTaskStaffAssignmentService(MaintenanceService maintenanceService, StaffService staffService) {
        this.maintenanceService = maintenanceService;
        this.staffService = staffService;
    }

    public StaffAssignment getStaffAssignmentById(String id) {
        return staffService.findStaffAssignmentById(id);
    }

    public List<String> getStaffAssignmentAllIds() {
        return staffService.getStaffAssignmentAllIds();
    }

    public boolean isStaffAssignmentUsed(String id) {
        return isStaffAssignmentUsedByOtherTask(id, null);
    }

    public boolean isStaffAssignmentUsedByOtherTask(String assignmentId, String excludeTaskId) {
        if (assignmentId == null || assignmentId.isBlank()) {
            return false;
        }
        for (MaintenanceTask maintenanceTask : maintenanceService.findAllMaintenanceTask()) {
            if (maintenanceTask != null
                    && assignmentId.equals(maintenanceTask.getAssignmentId())
                    && !Objects.equals(maintenanceTask.getId(), excludeTaskId)) {
                return true;
            }
        }
        return false;
    }

    public void deleteStaffAssignment(String id) {
        StaffAssignment staffAssignment = staffService.findStaffAssignmentById(id);
        if (isStaffAssignmentUsed(staffAssignment.getId())) {
            throw new IllegalStateException("Cannot delete: StaffAssignment with ID " + staffAssignment.getId() + " is used.");
        }
        staffService.deleteStaffAssignment(staffAssignment.getId());
    }
}