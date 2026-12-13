package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class MaintenanceService {
    private final BaseRepository<MaintenanceTask> maintenanceTaskRepository;
    private final BaseRepository<ElectricalAsset> electricalAssetRepository;

    public MaintenanceService(
            BaseRepository<MaintenanceTask> maintenanceTaskRepository,
            BaseRepository<ElectricalAsset> electricalAssetRepository
    ) {
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.electricalAssetRepository = electricalAssetRepository;
    }

    private void validateIdNotBlank(String id, String entityName) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(entityName + " ID must not be blank.");
        }
    }

    public MaintenanceTask saveMaintenanceTask(MaintenanceTask maintenanceTask) {
        if (maintenanceTask == null) {
            throw new IllegalArgumentException("MaintenanceTask must not be null.");
        }
        if (maintenanceTask.getId() != null && maintenanceTaskRepository.findById(maintenanceTask.getId()) != null) {
            throw new RuntimeException("MaintenanceTask with ID " + maintenanceTask.getId() + " already exists.");
        }
        return maintenanceTaskRepository.save(maintenanceTask);
    }

    public MaintenanceTask updateMaintenanceTask(MaintenanceTask maintenanceTask) {
        if (maintenanceTask == null) {
            throw new IllegalArgumentException("MaintenanceTask must not be null.");
        }
        findMaintenanceTaskById(maintenanceTask.getId());
        return maintenanceTaskRepository.update(maintenanceTask);
    }

    public List<MaintenanceTask> findAllMaintenanceTask() {
        return maintenanceTaskRepository.findAll();
    }

    public MaintenanceTask findMaintenanceTaskById(String id) {
        validateIdNotBlank(id, "MaintenanceTask");
        MaintenanceTask maintenanceTask = maintenanceTaskRepository.findById(id);
        if (maintenanceTask == null) {
            throw new RuntimeException("MaintenanceTask with ID " + id + " not found.");
        }
        return maintenanceTask;
    }

    public void deleteMaintenanceTask(String id) {
        MaintenanceTask maintenanceTask = findMaintenanceTaskById(id);
        maintenanceTaskRepository.delete(maintenanceTask.getId());
    }

    public String getMaintenanceTaskNewId() {
        return maintenanceTaskRepository.getNewId();
    }

    public List<String> getMaintenanceTaskAllIds() {
        return maintenanceTaskRepository.getAllIds();
    }

    private static final Map<String, Comparator<MaintenanceTask>> MAINTENANCE_TASK_SORT = Map.of(
            "id", Comparator.comparing(MaintenanceTask::getId, QueryHelper::compareIds),
            "description", Comparator.comparing(MaintenanceTask::getDescription),
            "floorId", Comparator.comparing(MaintenanceTask::getFloorId, QueryHelper::compareIds),
            "status", Comparator.comparing((MaintenanceTask m) -> m.getStatus() != null ? m.getStatus().name() : ""),
            "assignmentId", Comparator.comparing(MaintenanceTask::getAssignmentId, QueryHelper::compareIds)
    );

    public List<MaintenanceTask> findMaintenanceTask(String description, Integer minFloorId, MaintenanceTaskStatus status, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                maintenanceTaskRepository.findAll(),
                maintenanceTask -> QueryHelper.containsIgnoreCase(maintenanceTask.getDescription(), description)
                        && QueryHelper.inRange(Integer.parseInt(maintenanceTask.getFloorId()), minFloorId, null)
                        && (status == null || maintenanceTask.getStatus() == status),
                MAINTENANCE_TASK_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }

    public ElectricalAsset saveElectricalAsset(ElectricalAsset electricalAsset) {
        if (electricalAsset == null) {
            throw new IllegalArgumentException("ElectricalAsset must not be null.");
        }
        if (electricalAsset.getId() != null && electricalAssetRepository.findById(electricalAsset.getId()) != null) {
            throw new RuntimeException("ElectricalAsset with ID " + electricalAsset.getId() + " already exists.");
        }
        return electricalAssetRepository.save(electricalAsset);
    }

    public ElectricalAsset updateElectricalAsset(ElectricalAsset electricalAsset) {
        if (electricalAsset == null) {
            throw new IllegalArgumentException("ElectricalAsset must not be null.");
        }
        findElectricalAssetById(electricalAsset.getId());
        return electricalAssetRepository.update(electricalAsset);
    }

    public List<ElectricalAsset> findAllElectricalAsset() {
        return electricalAssetRepository.findAll();
    }

    public ElectricalAsset findElectricalAssetById(String id) {
        validateIdNotBlank(id, "ElectricalAsset");
        ElectricalAsset electricalAsset = electricalAssetRepository.findById(id);
        if (electricalAsset == null) {
            throw new RuntimeException("ElectricalAsset with ID " + id + " not found.");
        }
        return electricalAsset;
    }

    public boolean isElectricalAssetUsed(String assetId) {
        if (assetId == null || assetId.isBlank()) {
            return false;
        }
        ElectricalAsset asset = findElectricalAssetById(assetId);
        return asset.getStatus() == com.example.mallmanagementsystem.model.ElectricalAssetStatus.WORKING;
    }

    public void deleteElectricalAsset(String id) {
        ElectricalAsset electricalAsset = findElectricalAssetById(id);
        electricalAssetRepository.delete(electricalAsset.getId());
    }

    public String getElectricalAssetNewId() {
        return electricalAssetRepository.getNewId();
    }

    public List<String> getElectricalAssetAllIds() {
        return electricalAssetRepository.getAllIds();
    }

    private static final Map<String, Comparator<ElectricalAsset>> ELECTRICAL_ASSET_SORT = Map.of(
            "id", Comparator.comparing(ElectricalAsset::getId, QueryHelper::compareIds),
            "floorId", Comparator.comparing(ElectricalAsset::getFloorId, QueryHelper::compareIds),
            "type", Comparator.comparing((ElectricalAsset e) -> e.getType() != null ? e.getType().name() : ""),
            "status", Comparator.comparing((ElectricalAsset e) -> e.getStatus() != null ? e.getStatus().name() : "")
    );

    public List<ElectricalAsset> findElectricalAsset(Integer minFloorId, ElectricalAssetType type, ElectricalAssetStatus status, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                electricalAssetRepository.findAll(),
                electricalAsset -> QueryHelper.inRange(Integer.parseInt(electricalAsset.getFloorId()), minFloorId, null)
                        && (type == null || electricalAsset.getType() == type)
                        && (status == null || electricalAsset.getStatus() == status),
                ELECTRICAL_ASSET_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }
}