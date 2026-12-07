package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.ElectricalAsset;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ElectricalAssetFloorService {
    private final StructureService structureService;
    private final MaintenanceService maintenanceService;

    public ElectricalAssetFloorService(StructureService structureService, MaintenanceService maintenanceService) {
        this.structureService = structureService;
        this.maintenanceService = maintenanceService;
    }

    private void validateElectricalAssetInput(ElectricalAsset electricalAsset) {
        if (electricalAsset == null) {
            throw new IllegalArgumentException("ElectricalAsset must not be null.");
        }
        if (electricalAsset.getFloorId() == null || electricalAsset.getFloorId().isBlank()) {
            throw new IllegalArgumentException("ElectricalAsset floorId must not be blank.");
        }
    }

    public void saveElectricalAsset(ElectricalAsset electricalAsset) {
        validateElectricalAssetInput(electricalAsset);
        structureService.getFloorById(electricalAsset.getFloorId());
        ElectricalAsset savedElectricalAsset = maintenanceService.saveElectricalAsset(electricalAsset);
        structureService.addElectricalAssetToFloor(savedElectricalAsset);
    }

    public void updateElectricalAsset(ElectricalAsset electricalAsset) {
        validateElectricalAssetInput(electricalAsset);
        if (electricalAsset.getId() == null || electricalAsset.getId().isBlank()) {
            throw new IllegalArgumentException("ElectricalAsset ID must not be blank.");
        }
        ElectricalAsset existingAsset = maintenanceService.findElectricalAssetById(electricalAsset.getId());
        structureService.getFloorById(electricalAsset.getFloorId());
        if (!Objects.equals(existingAsset.getFloorId(), electricalAsset.getFloorId())) {
            structureService.deleteElectricalAssetFromFloor(existingAsset.getId(), existingAsset.getFloorId());
        }
        ElectricalAsset updatedAsset = maintenanceService.updateElectricalAsset(electricalAsset);
        structureService.addElectricalAssetToFloor(updatedAsset);
    }

    public void deleteElectricalAsset(String id) {
        ElectricalAsset electricalAsset = maintenanceService.findElectricalAssetById(id);
        if (isElectricalAssetUsed(electricalAsset.getId())) {
            throw new IllegalStateException("Cannot delete: ElectricalAsset with ID " + id + " is used.");
        }
        structureService.deleteElectricalAssetFromFloor(electricalAsset.getId(), electricalAsset.getFloorId());
        maintenanceService.deleteElectricalAsset(electricalAsset.getId());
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
        if (id == null || id.isBlank()) {
            return false;
        }
        return maintenanceService.isElectricalAssetUsed(id);
    }
}