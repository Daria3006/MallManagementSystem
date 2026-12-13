package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StaffService {
    private final BaseRepository<SecurityStaff> securityStaffRepository;
    private final BaseRepository<MaintenanceStaff> maintenanceStaffRepository;
    private final BaseRepository<StaffAssignment> staffAssignmentRepository;

    public StaffService(
            BaseRepository<SecurityStaff> securityStaffRepository,
            BaseRepository<MaintenanceStaff> maintenanceStaffRepository,
            BaseRepository<StaffAssignment> staffAssignmentRepository){
        this.securityStaffRepository = securityStaffRepository;
        this.maintenanceStaffRepository = maintenanceStaffRepository;
        this.staffAssignmentRepository = staffAssignmentRepository;
    }

    private void validateBadgeNumberUnique(SecurityStaff securityStaff) {
        if (securityStaff == null) {
            throw new IllegalArgumentException("SecurityStaff must not be null.");
        }
        String badgeNo = securityStaff.getBadgeNo();
        if (badgeNo == null || badgeNo.isBlank()) {
            throw new IllegalArgumentException("Badge number must not be blank.");
        }
        String normalizedBadge = badgeNo.trim();

        boolean exists = securityStaffRepository.findAll().stream()
                .filter(existing -> !Objects.equals(existing.getId(), securityStaff.getId()))
                .anyMatch(existing -> existing.getBadgeNo() != null
                        && existing.getBadgeNo().trim().equalsIgnoreCase(normalizedBadge));

        if (exists) {
            throw new IllegalArgumentException("BadgeNo " + normalizedBadge + " already exists.");
        }
    }

    private void removeAssignmentFromAllMaintenanceStaff(String assignmentId) {
        if (assignmentId == null) {
            return;
        }
        for (MaintenanceStaff staff : maintenanceStaffRepository.findAll()) {
            if (staff != null && staff.getAssignments() != null
                    && staff.getAssignments().removeIf(a -> Objects.equals(a.getId(), assignmentId))) {
                maintenanceStaffRepository.update(staff);
            }
        }
    }

    private boolean securityStaffIdExists(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return securityStaffRepository.findById(id) != null;
    }

    public SecurityStaff saveSecurityStaff(SecurityStaff securityStaff) {
        validateBadgeNumberUnique(securityStaff);
        if (securityStaffIdExists(securityStaff.getId())) {
            throw new RuntimeException("Staff with ID " + securityStaff.getId() + " already exists.");
        }
        return securityStaffRepository.save(securityStaff);
    }

    public SecurityStaff updateSecurityStaff(SecurityStaff securityStaff) {
        validateBadgeNumberUnique(securityStaff);
        if (securityStaff.getId() == null || securityStaffRepository.findById(securityStaff.getId()) == null) {
            throw new RuntimeException("Cannot update: SecurityStaff with ID " + securityStaff.getId() + " not found.");
        }
        return securityStaffRepository.update(securityStaff);
    }

    public List<SecurityStaff> findAllSecurityStaff() {
        return securityStaffRepository.findAll();
    }

    public SecurityStaff findSecurityStaffById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("SecurityStaff ID must not be blank.");
        }
        SecurityStaff securityStaff = securityStaffRepository.findById(id);
        if (securityStaff == null) {
            throw new RuntimeException("SecurityStaff with ID " + id + " not found.");
        }
        return securityStaff;
    }

    public void deleteSecurityStaff(String id) {
        SecurityStaff securityStaff = findSecurityStaffById(id);
        securityStaffRepository.delete(securityStaff.getId());
    }

    public String getNewSecurityStaffId() {
        return securityStaffRepository.getNewId();
    }

    public List<String> getAllSecurityStaffIds() {
        return securityStaffRepository.getAllIds();
    }

    private static final Map<String, Comparator<SecurityStaff>> SECURITY_STAFF_SORT = Map.of(
            "id", Comparator.comparing(SecurityStaff::getId, QueryHelper::compareIds),
            "name", Comparator.comparing(SecurityStaff::getName),
            "badgeNo", Comparator.comparing(SecurityStaff::getBadgeNo, QueryHelper::compareIds)
    );

    public List<SecurityStaff> findSecurityStaff(String name, Integer minBadgeNo, Integer maxBadgeNo, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                securityStaffRepository.findAll(),
                securityStaff -> QueryHelper.containsIgnoreCase(securityStaff.getName(), name)
                        && QueryHelper.inRange(Integer.parseInt(securityStaff.getBadgeNo()), minBadgeNo, maxBadgeNo),
                SECURITY_STAFF_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }


    private boolean maintenanceStaffIdExists(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return securityStaffRepository.findById(id) != null;
    }

    public MaintenanceStaff saveMaintenanceStaff(MaintenanceStaff maintenanceStaff) {
        if (maintenanceStaff == null) {
            throw new IllegalArgumentException("MaintenanceStaff must not be null.");
        }
        if (maintenanceStaffIdExists(maintenanceStaff.getId())) {
            throw new RuntimeException("Staff with ID " + maintenanceStaff.getId() + " already exists.");
        }
        if (maintenanceStaff.getAssignments() == null) {
            maintenanceStaff.setAssignments(new ArrayList<>());
        }
        return maintenanceStaffRepository.save(maintenanceStaff);
    }


    public MaintenanceStaff updateMaintenanceStaff(MaintenanceStaff maintenanceStaff) {
        if (maintenanceStaff == null) {
            throw new IllegalArgumentException("MaintenanceStaff must not be null.");
        }
        MaintenanceStaff existing = findMaintenanceStaffById(maintenanceStaff.getId());
        maintenanceStaff.setAssignments(
                existing.getAssignments() != null ? existing.getAssignments() : new ArrayList<>()
        );
        return maintenanceStaffRepository.update(maintenanceStaff);
    }


    public List<MaintenanceStaff> findAllMaintenanceStaff() {
        return maintenanceStaffRepository.findAll();
    }

    public MaintenanceStaff findMaintenanceStaffById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("MaintenanceStaff ID must not be blank.");
        }
        MaintenanceStaff maintenanceStaff = maintenanceStaffRepository.findById(id);
        if (maintenanceStaff == null) {
            throw new RuntimeException("MaintenanceStaff with ID " + id + " not found.");
        }
        return maintenanceStaff;
    }

    public void deleteMaintenanceStaff(String id) {
        MaintenanceStaff maintenanceStaff = findMaintenanceStaffById(id);
        if (isMaintenanceStaffUsed(maintenanceStaff.getId())) {
            throw new IllegalStateException("Cannot delete: MaintenanceStaff with ID " + maintenanceStaff.getId() + " is used.");
        }
        maintenanceStaffRepository.delete(maintenanceStaff.getId());
    }

    public String getNewId() {
        return maintenanceStaffRepository.getNewId();
    }

    public List<String> getAllMaintenanceStaffIds() {
        return maintenanceStaffRepository.getAllIds();
    }

    public boolean isMaintenanceStaffUsed(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        for (StaffAssignment staffAssignment : staffAssignmentRepository.findAll()) {
            if (staffAssignment != null && id.equals(staffAssignment.getStaffId())) {
                return true;
            }
        }
        return false;
    }

    private static final Map<String, Comparator<MaintenanceStaff>> MAINTENANCE_STAFF_SORT = Map.of(
            "id", Comparator.comparing(MaintenanceStaff::getId, QueryHelper::compareIds),
            "name", Comparator.comparing(MaintenanceStaff::getName),
            "type", Comparator.comparing((MaintenanceStaff m) -> m.getType() != null ? m.getType().name() : ""),
            "assignmentsCount", Comparator.comparingInt((MaintenanceStaff m) -> QueryHelper.listSize(m.getAssignments()))
    );

    public List<MaintenanceStaff> findMaintenanceStaff(String name, MaintenanceStaffType type, Integer minAssignments, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                maintenanceStaffRepository.findAll(),
                maintenanceStaff -> QueryHelper.containsIgnoreCase(maintenanceStaff.getName(), name)
                        && (type == null || maintenanceStaff.getType() == type)
                        && QueryHelper.inRange(maintenanceStaff.getAssignments().size(), minAssignments, null),
                MAINTENANCE_STAFF_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }

    public StaffAssignment saveStaffAssignment(StaffAssignment staffAssignment) {
        if (staffAssignment == null) {
            throw new IllegalArgumentException("StaffAssignment must not be null.");
        }
        if (staffAssignment.getStaffId() == null || staffAssignment.getStaffId().isBlank()) {
            throw new IllegalArgumentException("StaffAssignment staffId must not be blank.");
        }
        if (staffAssignment.getId() != null && staffAssignmentRepository.findById(staffAssignment.getId()) != null) {
            throw new RuntimeException("StaffAssignment with ID " + staffAssignment.getId() + " already exists.");
        }

        findMaintenanceStaffById(staffAssignment.getStaffId());
        StaffAssignment saved = staffAssignmentRepository.save(staffAssignment);
        addStaffAssignmentToMaintenanceStaff(saved);
        return saved;
    }

    public StaffAssignment updateStaffAssignment(StaffAssignment staffAssignment) {
        if (staffAssignment == null) {
            throw new IllegalArgumentException("StaffAssignment must not be null.");
        }
        if (staffAssignment.getId() == null || staffAssignmentRepository.findById(staffAssignment.getId()) == null) {
            throw new RuntimeException("Cannot update: StaffAssignment with ID " + staffAssignment.getId() + " not found.");
        }
        if (staffAssignment.getStaffId() == null || staffAssignment.getStaffId().isBlank()) {
            throw new IllegalArgumentException("StaffAssignment staffId must not be blank.");
        }

        findMaintenanceStaffById(staffAssignment.getStaffId());
        removeAssignmentFromAllMaintenanceStaff(staffAssignment.getId());

        StaffAssignment updated = staffAssignmentRepository.update(staffAssignment);
        addStaffAssignmentToMaintenanceStaff(updated);
        return updated;
    }

    public List<StaffAssignment> findAllStaffAssignment() {
        return staffAssignmentRepository.findAll();
    }

    public StaffAssignment findStaffAssignmentById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("StaffAssignment ID must not be blank.");
        }
        StaffAssignment staffAssignment = staffAssignmentRepository.findById(id);
        if (staffAssignment == null) {
            throw new RuntimeException("StaffAssignment with ID " + id + " not found.");
        }
        return staffAssignment;
    }

    public void deleteStaffAssignment(String id) {
        StaffAssignment existing = findStaffAssignmentById(id);
        deleteStaffAssignmentFromMaintenanceStaff(existing);
        staffAssignmentRepository.delete(existing.getId());
    }

    public String getStaffAssignmentNewId() {
        return staffAssignmentRepository.getNewId();
    }

    public List<String> getStaffAssignmentAllIds() {
        return staffAssignmentRepository.getAllIds();
    }

    public void addStaffAssignmentToMaintenanceStaff(StaffAssignment staffAssignment) {
        if (staffAssignment == null || staffAssignment.getStaffId() == null) {
            return;
        }
        MaintenanceStaff maintenanceStaff = findMaintenanceStaffById(staffAssignment.getStaffId());
        if (maintenanceStaff.getAssignments() == null) {
            maintenanceStaff.setAssignments(new ArrayList<>());
        }
        maintenanceStaff.getAssignments().removeIf(p -> Objects.equals(p.getId(), staffAssignment.getId()));
        maintenanceStaff.addAssignment(staffAssignment);
        maintenanceStaffRepository.update(maintenanceStaff);
    }

    public void deleteStaffAssignmentFromMaintenanceStaff(StaffAssignment staffAssignment) {
        if (staffAssignment == null || staffAssignment.getStaffId() == null) {
            return;
        }
        MaintenanceStaff maintenanceStaff = maintenanceStaffRepository.findById(staffAssignment.getStaffId());
        if (maintenanceStaff != null && maintenanceStaff.getAssignments() != null) {
            boolean removed = maintenanceStaff.getAssignments()
                    .removeIf(p -> Objects.equals(p.getId(), staffAssignment.getId()));
            if (removed) {
                maintenanceStaffRepository.update(maintenanceStaff);
            }
        }
    }

    private static final Map<String, Comparator<StaffAssignment>> STAFF_ASSIGNMENT_SORT = Map.of(
            "id", Comparator.comparing(StaffAssignment::getId, QueryHelper::compareIds),
            "staffId", Comparator.comparing(StaffAssignment::getStaffId, QueryHelper::compareIds),
            "shift", Comparator.comparing((StaffAssignment s) -> s.getShift() != null ? s.getShift().name() : "")
    );

    public List<StaffAssignment> findStaffAssignment(Integer minStaffId, Integer maxStaffId, StaffAssignmentShift shift, String sortBy, String sortDir) {
        return QueryHelper.filterAndSort(
                staffAssignmentRepository.findAll(),
                staffAssignment -> QueryHelper.inRange(Integer.parseInt(staffAssignment.getStaffId()), minStaffId, maxStaffId)
                        && (shift == null || staffAssignment.getShift() == shift),
                STAFF_ASSIGNMENT_SORT,
                sortBy,
                sortDir,
                "id"
        );
    }
}