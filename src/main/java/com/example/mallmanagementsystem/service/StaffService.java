package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class StaffService {
    private final BaseRepository<SecurityStaff> securityStaffRepository;
    private final BaseRepository<MaintenanceStaff> maintenanceStaffRepository;
    private final BaseRepository<StaffAssignment> staffAssignmentRepository;

    public StaffService(
            BaseRepository<SecurityStaff> securityStaffRepository,
            BaseRepository<MaintenanceStaff> maintenanceStaffRepository,
            BaseRepository<StaffAssignment> staffAssignmentRepository
    ) {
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

    private boolean staffIdExists(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return securityStaffRepository.findById(id) != null
                || maintenanceStaffRepository.findById(id) != null;
    }

    private String getNewSharedStaffId() {
        Set<String> existingIds = new HashSet<>(securityStaffRepository.getAllIds());
        existingIds.addAll(maintenanceStaffRepository.getAllIds());
        int newId = 1;
        while (existingIds.contains(String.valueOf(newId))) {
            newId++;
        }
        return String.valueOf(newId);
    }

    public SecurityStaff saveSecurityStaff(SecurityStaff securityStaff) {
        validateBadgeNumberUnique(securityStaff);
        if (staffIdExists(securityStaff.getId())) {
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
        return getNewSharedStaffId();
    }

    public List<String> getAllSecurityStaffIds() {
        return securityStaffRepository.getAllIds();
    }

    public MaintenanceStaff saveMaintenanceStaff(MaintenanceStaff maintenanceStaff) {
        if (maintenanceStaff == null) {
            throw new IllegalArgumentException("MaintenanceStaff must not be null.");
        }
        if (staffIdExists(maintenanceStaff.getId())) {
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
        return getNewSharedStaffId();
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
}