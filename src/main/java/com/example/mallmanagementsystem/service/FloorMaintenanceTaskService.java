package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class FloorMaintenanceTaskService {
    private final StructureService structureService;
    private final MaintenanceService maintenanceService;
    private final MaintenanceTaskStaffAssignmentService staffAssignmentService;
    private final StaffService staffService;

    public FloorMaintenanceTaskService(
            StructureService structureService,
            MaintenanceService maintenanceService,
            MaintenanceTaskStaffAssignmentService staffAssignmentService,
            StaffService staffService
    ) {
        this.structureService = structureService;
        this.maintenanceService = maintenanceService;
        this.staffAssignmentService = staffAssignmentService;
        this.staffService = staffService;
    }

    private void validateMaintenanceTaskInput(MaintenanceTask maintenanceTask) {
        if (maintenanceTask == null) {
            throw new IllegalArgumentException("MaintenanceTask must not be null.");
        }
        if (maintenanceTask.getFloorId() == null || maintenanceTask.getFloorId().isBlank()) {
            throw new IllegalArgumentException("MaintenanceTask floorId must not be blank.");
        }
        if (maintenanceTask.getAssignmentId() == null || maintenanceTask.getAssignmentId().isBlank()) {
            throw new IllegalArgumentException("MaintenanceTask assignmentId must not be blank.");
        }
    }

    private void validateIdNotBlank(String id, String fieldName) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
    }

    public void saveMaintenanceTask(MaintenanceTask maintenanceTask) {
        validateMaintenanceTaskInput(maintenanceTask);
        structureService.getFloorById(maintenanceTask.getFloorId());
        staffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId());
        if (staffAssignmentService.isStaffAssignmentUsedByOtherTask(maintenanceTask.getAssignmentId(), null)) {
            throw new IllegalStateException("StaffAssignment with ID " + maintenanceTask.getAssignmentId() + " is already assigned to another MaintenanceTask.");
        }
        MaintenanceTask savedTask = maintenanceService.saveMaintenanceTask(maintenanceTask);
        structureService.addMaintenanceTaskToFloor(savedTask);
    }

    public void updateMaintenanceTask(MaintenanceTask maintenanceTask) {
        validateMaintenanceTaskInput(maintenanceTask);
        validateIdNotBlank(maintenanceTask.getId(), "MaintenanceTask ID");
        MaintenanceTask existingTask = maintenanceService.findMaintenanceTaskById(maintenanceTask.getId());
        structureService.getFloorById(maintenanceTask.getFloorId());
        staffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId());
        if (staffAssignmentService.isStaffAssignmentUsedByOtherTask(maintenanceTask.getAssignmentId(), maintenanceTask.getId())) {
            throw new IllegalStateException("StaffAssignment with ID " + maintenanceTask.getAssignmentId() + " is already assigned to another MaintenanceTask.");
        }
        if (!Objects.equals(existingTask.getFloorId(), maintenanceTask.getFloorId())) {
            structureService.deleteMaintenanceTaskFromFloor(existingTask.getId(), existingTask.getFloorId());
        }
        MaintenanceTask updatedTask = maintenanceService.updateMaintenanceTask(maintenanceTask);
        structureService.addMaintenanceTaskToFloor(updatedTask);
    }

    public void deleteMaintenanceTask(String maintenanceTaskId) {
        MaintenanceTask task = maintenanceService.findMaintenanceTaskById(maintenanceTaskId);
        String assignmentId = task.getAssignmentId();

        structureService.deleteMaintenanceTaskFromFloor(maintenanceTaskId, task.getFloorId());
        maintenanceService.deleteMaintenanceTask(maintenanceTaskId);

        if (assignmentId != null && !assignmentId.isBlank()) {
            staffService.deleteStaffAssignment(assignmentId);
        }
    }

    public List<String> getAllFloorIds() {
        return structureService.getFloorAllIds();
    }

}