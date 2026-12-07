package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FloorMaintenanceTaskService {
    private final StructureService structureService;
    private final MaintenanceService maintenanceService;
    private final MaintenanceTaskStaffAssignmentService staffAssignmentService;

    public FloorMaintenanceTaskService(StructureService structureService, MaintenanceService maintenanceService, MaintenanceTaskStaffAssignmentService staffAssignmentService) {
        this.structureService = structureService;
        this.maintenanceService = maintenanceService;
        this.staffAssignmentService = staffAssignmentService;
    }

    public Floor getFloorById(String id) {
        return structureService.getFloorById(id);
    }

    public void saveMaintenanceTask(MaintenanceTask maintenanceTask) {
        structureService.getFloorById(maintenanceTask.getFloorId());
        staffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId());
        MaintenanceTask savedTask = maintenanceService.saveMaintenanceTask(maintenanceTask);
        structureService.addMaintenanceTaskToFloor(savedTask);
    }

    public void updateMaintenanceTask(MaintenanceTask maintenanceTask) {
        maintenanceService.findMaintenanceTaskById(maintenanceTask.getId());
        structureService.getFloorById(maintenanceTask.getFloorId());
        staffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId());
        MaintenanceTask updatedTask = maintenanceService.updateMaintenanceTask(maintenanceTask);
        structureService.addMaintenanceTaskToFloor(updatedTask);
    }

    public void deleteMaintenanceTask(String taskId) {
        MaintenanceTask maintenanceTask = maintenanceService.findMaintenanceTaskById(taskId);
        structureService.deleteMaintenanceTaskFromFloor(taskId, maintenanceTask.getFloorId());
        maintenanceService.deleteMaintenanceTask(taskId);
    }

    public List<String> getAllFloorIds() {
        return structureService.getFloorAllIds();
    }


    public List<String> getFloorShopsIds(Floor floor) {
        List<String> shops = new ArrayList<>();
        for (Shop shop : floor.getShops()) {
            shops.add(shop.getId());
        }
        return shops;
    }

    public List<String> getFloorMaintenanceTasksAllIds(Floor floor) {
        List<String> maintenanceTasks = new ArrayList<>();
        for (MaintenanceTask maintenanceTask : floor.getTasks()) {
            maintenanceTasks.add(maintenanceTask.getId());
        }
        return maintenanceTasks;
    }

    public List<String> getFloorElectricalAssetsAllIds(Floor floor) {
        List<String> electricalAssets = new ArrayList<>();
        for (ElectricalAsset electricalAsset : floor.getElectricals()) {
            electricalAssets.add(electricalAsset.getId());
        }
        return electricalAssets;
    }
}
