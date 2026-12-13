package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StructureService {
    private final BaseRepository<Mall> mallRepository;
    private final BaseRepository<Floor> floorRepository;

    public StructureService(BaseRepository<Mall> mallRepository, BaseRepository<Floor> floorRepository) {
        this.mallRepository = mallRepository;
        this.floorRepository = floorRepository;
    }

    public Mall saveMall(Mall mall) {
        if (!mallRepository.findAll().isEmpty()) {
            throw new RuntimeException("Only one Mall can exist.");
        }
        if (mallRepository.findById(mall.getId()) != null) {
            throw new RuntimeException("Mall with ID " + mall.getId() + " already exists.");
        }
        if (mall.getFloors() == null) {
            mall.setFloors(new ArrayList<>());
        }
        return mallRepository.save(mall);
    }

    public List<Mall> getAllMalls() {
        return mallRepository.findAll();
    }

    public Mall getMallById(String id) {
        Mall mall = mallRepository.findById(id);
        if (mall == null) {
            throw new RuntimeException("Mall with ID " + id + " not found.");
        }
        return mall;
    }

    public void deleteMall(String id) {
        if (this.isMallUsed(id)) {
            throw new RuntimeException("Cannot delete: Mall with ID " + id + " is used.");
        }
        Mall mall = mallRepository.findById(id);
        if (mall == null) {
            throw new RuntimeException("Cannot delete: Mall with ID " + id + " not found.");
        }
        mallRepository.delete(id);
    }

    public Mall updateMall(Mall mall) {
        Mall existingMall = this.getMallById(mall.getId());
        if (existingMall.getFloors() != null) {
            mall.setFloors(existingMall.getFloors());
        } else {
            mall.setFloors(new ArrayList<>());
        }
        return mallRepository.update(mall);
    }

    public boolean isMallUsed(String id) {
        Mall mall = mallRepository.findById(id);
        if (mall != null && mall.getFloors() != null) {
            return !mall.getFloors().isEmpty();
        }
        return false;
    }

    private static final Map<String, Comparator<Mall>> MALL_SORT = Map.of(
            "id", Comparator.comparing(Mall::getId, QueryHelper::compareIds),
            "name", Comparator.comparing((Mall m) -> Objects.toString(m.getName(), ""), String.CASE_INSENSITIVE_ORDER),
            "city", Comparator.comparing((Mall m) -> Objects.toString(m.getCity(), ""), String.CASE_INSENSITIVE_ORDER),
            "street", Comparator.comparing((Mall m) -> Objects.toString(m.getStreet(), ""), String.CASE_INSENSITIVE_ORDER),
            "number", Comparator.comparingInt(Mall::getNumber),
            "floorsCount", Comparator.comparingInt((Mall m) -> QueryHelper.listSize(m.getFloors()))
    );

    public List<Mall> findMalls(String name, String city, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                mallRepository.findAll(),
                mall -> QueryHelper.containsIgnoreCase(mall.getName(), name)
                        && QueryHelper.containsIgnoreCase(mall.getCity(), city),
                MALL_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }

    public Floor saveFloor(Floor floor) {
        validateFloorNumberUnique(floor);
        if (floorRepository.findById(floor.getId()) != null) {
            throw new RuntimeException("Floor with ID " + floor.getId() + " already exists.");
        }
        if (floor.getMallId() == null || floor.getMallId().isBlank()) {
            throw new RuntimeException("Cannot create Floor: Mall ID is required.");
        }
        this.getMallById(floor.getMallId());
        if (floor.getShops() == null) floor.setShops(new ArrayList<>());
        if (floor.getTasks() == null) floor.setTasks(new ArrayList<>());
        if (floor.getElectricals() == null) floor.setElectricals(new ArrayList<>());
        Floor savedFloor = floorRepository.save(floor);
        this.addFloorToMall(savedFloor);
        return savedFloor;
    }

    public Floor updateFloor(Floor floor) {
        validateFloorNumberUnique(floor);
        Floor existingFloor = this.getFloorById(floor.getId());
        if (floor.getMallId() == null || floor.getMallId().isBlank()) {
            floor.setMallId(existingFloor.getMallId());
        }
        if (floor.getMallId() == null || floor.getMallId().isBlank()) {
            throw new RuntimeException("Cannot update Floor: Mall ID is required.");
        }
        this.getMallById(floor.getMallId());
        if (existingFloor.getShops() != null) {
            floor.setShops(existingFloor.getShops());
        } else {
            floor.setShops(new ArrayList<>());
        }
        if (existingFloor.getTasks() != null) {
            floor.setTasks(existingFloor.getTasks());
        } else {
            floor.setTasks(new ArrayList<>());
        }
        if (existingFloor.getElectricals() != null) {
            floor.setElectricals(existingFloor.getElectricals());
        } else {
            floor.setElectricals(new ArrayList<>());
        }
        Floor updatedFloor = floorRepository.update(floor);
        this.addFloorToMall(updatedFloor);
        return updatedFloor;
    }

    public List<Floor> getAllFloors() {
        return floorRepository.findAll();
    }

    public Floor getFloorById(String id) {
        Floor floor = floorRepository.findById(id);
        if (floor == null) {
            throw new RuntimeException("Floor with ID " + id + " not found.");
        }
        return floor;
    }

    public void deleteFloor(String id) {
        if (this.isFloorUsed(id)) {
            throw new RuntimeException("Cannot delete: Floor with ID " + id + " is used.");
        }
        Floor floor = floorRepository.findById(id);
        if (floor == null) {
            throw new RuntimeException("Cannot delete: Floor with ID " + id + " not found.");
        }
        List<Mall> allMalls = mallRepository.findAll();
        if (!allMalls.isEmpty()) {
            Mall theMall = allMalls.get(0);
            if (theMall.getFloors() != null) {
                theMall.getFloors().removeIf(f -> f.getId().equals(id));
                mallRepository.update(theMall);
            }
        }
        floorRepository.delete(id);
    }

    public String getFloorNewId() {
        return floorRepository.getNewId();
    }

    public List<String> getFloorAllIds() {
        return floorRepository.getAllIds();
    }

    private void validateFloorNumberUnique(Floor floor) {
        boolean exists = floorRepository.findAll().stream().anyMatch(f -> !f.getId().equals(floor.getId()) && f.getNumber() == floor.getNumber());
        if (exists) {
            throw new RuntimeException("Floor number " + floor.getNumber() + " already exists.");
        }
    }

    private void addFloorToMall(Floor floor) {
        List<Mall> allMalls = mallRepository.findAll();
        if (!allMalls.isEmpty()) {
            Mall theMall = allMalls.get(0);
            if (theMall.getFloors() == null) {
                theMall.setFloors(new ArrayList<>());
            }
            theMall.getFloors().removeIf(f -> f.getId().equals(floor.getId()));
            theMall.getFloors().add(floor);
            mallRepository.update(theMall);
        }
    }

    public void addShopToFloor(Shop shop) {
        for (Floor f : floorRepository.findAll()) {
            if (f.getShops() != null && f.getShops().removeIf(s -> s.getId().equals(shop.getId()))) {
                floorRepository.update(f);
                this.addFloorToMall(f);
            }
        }

        if (shop.getFloorId() == null || shop.getFloorId().isEmpty()) {
            return;
        }
        Floor floor = floorRepository.findById(shop.getFloorId());
        if (floor != null) {
            if (floor.getShops() == null) {
                floor.setShops(new ArrayList<>());
            }
            floor.getShops().removeIf(s -> s.getId().equals(shop.getId()));
            floor.getShops().add(shop);
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }

    public void deleteShopFromFloor(String shopId, String floorId) {
        if (floorId == null || floorId.isEmpty()) return;
        Floor floor = floorRepository.findById(floorId);
        if (floor != null && floor.getShops() != null) {
            floor.getShops().removeIf(s -> s.getId().equals(shopId));
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }


    public void addMaintenanceTaskToFloor(MaintenanceTask task) {
        // 1. Scrub this task ID from ALL floors first
        for (Floor f : floorRepository.findAll()) {
            if (f.getTasks() != null && f.getTasks().removeIf(t -> t.getId().equals(task.getId()))) {
                floorRepository.update(f);
                this.addFloorToMall(f);
            }
        }

        if (task.getFloorId() == null || task.getFloorId().isEmpty()) return;
        Floor floor = floorRepository.findById(task.getFloorId());
        if (floor != null) {
            if (floor.getTasks() == null) floor.setTasks(new ArrayList<>());
            floor.getTasks().removeIf(t -> t.getId().equals(task.getId()));
            floor.getTasks().add(task);
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }

    public void deleteMaintenanceTaskFromFloor(String taskId, String floorId) {
        if (floorId == null || floorId.isEmpty()) return;
        Floor floor = floorRepository.findById(floorId);
        if (floor != null && floor.getTasks() != null) {
            floor.getTasks().removeIf(t -> t.getId().equals(taskId));
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }

    public void addElectricalAssetToFloor(ElectricalAsset electricalAsset) {
        for (Floor f : floorRepository.findAll()) {
            if (f.getElectricals() != null && f.getElectricals().removeIf(e -> e.getId().equals(electricalAsset.getId()))) {
                floorRepository.update(f);
                this.addFloorToMall(f);
            }
        }

        if (electricalAsset.getFloorId() == null || electricalAsset.getFloorId().isEmpty()) return;
        Floor floor = floorRepository.findById(electricalAsset.getFloorId());
        if (floor != null) {
            if (floor.getElectricals() == null) floor.setElectricals(new ArrayList<>());
            floor.getElectricals().removeIf(e -> e.getId().equals(electricalAsset.getId()));
            floor.getElectricals().add(electricalAsset);
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }

    public void deleteElectricalAssetFromFloor(String electricalAssetId, String floorId) {
        if (floorId == null || floorId.isEmpty()) return;
        Floor floor = floorRepository.findById(floorId);
        if (floor != null && floor.getElectricals() != null) {
            floor.getElectricals().removeIf(e -> e.getId().equals(electricalAssetId));
            floorRepository.update(floor);
            this.addFloorToMall(floor);
        }
    }

    public boolean isFloorUsed(String id) {
        Floor floor = floorRepository.findById(id);
        if (floor != null) {
            boolean hasShops = floor.getShops() != null && !floor.getShops().isEmpty();
            boolean hasTasks = floor.getTasks() != null && !floor.getTasks().isEmpty();
            boolean hasElectricals = floor.getElectricals() != null && !floor.getElectricals().isEmpty();
            return hasShops || hasTasks || hasElectricals;
        }
        return false;
    }

    private static final Map<String, Comparator<Floor>> FLOOR_SORT = Map.of(
            "id", Comparator.comparing(Floor::getId, QueryHelper::compareIds),
            "number", Comparator.comparingInt(Floor::getNumber),
            "shopsCount", Comparator.comparingInt((Floor f) -> QueryHelper.listSize(f.getShops())),
            "tasksCount", Comparator.comparingInt((Floor f) -> QueryHelper.listSize(f.getTasks())),
            "electricalsCount", Comparator.comparingInt((Floor f) -> QueryHelper.listSize(f.getElectricals()))
    );

    public List<Floor> findFloors(Integer minNumber, Integer maxNumber, Integer minShops, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                floorRepository.findAll(),
                floor -> QueryHelper.inRange(floor.getNumber(), minNumber, maxNumber)
                        && QueryHelper.inRange(QueryHelper.listSize(floor.getShops()), minShops, null),
                FLOOR_SORT,
                sortBy,
                sortDir,
                "number"
        );
    }
}