package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import com.example.mallmanagementsystem.repository.InMemoryRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("memory")
public class MemoryRepositoryConfig {

    @Bean public BaseRepository<MaintenanceTask> maintenanceTaskRepository() { return new InMemoryRepository<>(MaintenanceTask::getId); }
    @Bean public BaseRepository<ElectricalAsset> electricalAssetRepository() { return new InMemoryRepository<>(ElectricalAsset::getId); }
    @Bean public BaseRepository<MaintenanceStaff> maintenanceStaffRepository() { return new InMemoryRepository<>(MaintenanceStaff::getId); }
    @Bean public BaseRepository<SecurityStaff> securityStaffRepository() { return new InMemoryRepository<>(SecurityStaff::getId); }
    @Bean public BaseRepository<StaffAssignment> staffAssignmentRepository() { return new InMemoryRepository<>(StaffAssignment::getId); }
}