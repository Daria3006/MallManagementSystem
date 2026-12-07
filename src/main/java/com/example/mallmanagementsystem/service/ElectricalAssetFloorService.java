package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.ElectricalAsset;
import com.example.mallmanagementsystem.model.Floor;
import com.example.mallmanagementsystem.model.MaintenanceTask;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ElectricalAssetFloorService {
    private final StructureService structureService;
    private final MaintenanceService maintenanceService;

    public ElectricalAssetFloorService(StructureService structureService, MaintenanceService maintenanceService) {
        this.structureService = structureService;
        this.maintenanceService = maintenanceService;
    }

    public void saveElectricalAsset(ElectricalAsset electricalAsset) {
        ElectricalAsset savedElectricalAsset = maintenanceService.saveElectricalAsset(electricalAsset);
        structureService.addElectricalAssetToFloor(savedElectricalAsset);
    }

    public void updateElectricalAsset(ElectricalAsset electricalAsset) {
        ElectricalAsset updatedAsset = maintenanceService.updateElectricalAsset(electricalAsset);
        structureService.addElectricalAssetToFloor(electricalAsset);
    }

    public void deleteElectricalAsset(String id) {
        ElectricalAsset electricalAsset = maintenanceService.findElectricalAssetById(id);
        if (isElectricalAssetUsed(id)) {
            throw new RuntimeException("Cannot delete: ElectricalAsset with ID " + id + " is used.");
        }
        structureService.deleteElectricalAssetFromFloor(id, electricalAsset.getFloorId());
        maintenanceService.deleteElectricalAsset(id);
    }

    public String getElectricalAssetNewId() {
        return maintenanceService.getElectricalAssetNewId();
    }

    public List<String> getAllElectricalAssetIds() {
        return maintenanceService.getElectricalAssetAllIds();
    }

    public List<String> getAllFloorIds() {
        return structureService.getFloorAllIds();
    }

    public boolean isElectricalAssetUsed(String id) {
        for (Floor floor : structureService.getAllFloors()) {
            if (floor.getElectricals().contains(maintenanceService.findElectricalAssetById(id))) {
                return true;
            }
        }
        return false;
    }
}
