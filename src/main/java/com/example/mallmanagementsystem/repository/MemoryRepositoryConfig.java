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

    @Bean
    public BaseRepository<MaintenanceTask> maintenanceTaskRepository() {
        return new InMemoryRepository<>(MaintenanceTask::getId);
    }

    @Bean
    public BaseRepository<ElectricalAsset> electricalAssetRepository() {
        return new InMemoryRepository<>(ElectricalAsset::getId);
    }

    @Bean
    public BaseRepository<MaintenanceStaff> maintenanceStaffRepository() {
        return new InMemoryRepository<>(MaintenanceStaff::getId);
    }

    @Bean
    public BaseRepository<SecurityStaff> securityStaffRepository() {
        return new InMemoryRepository<>(SecurityStaff::getId);
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository() {
        return new InMemoryRepository<>(StaffAssignment::getId);
    }

    @Bean
    public BaseRepository<Mall> mallRepository() {
        return new InMemoryRepository<>(Mall::getId);
    }

    @Bean
    public BaseRepository<Floor> floorRepository() {
        return new InMemoryRepository<>(Floor::getId);
    }

    @Bean
    public BaseRepository<Shop> shopRepository() {
        return new InMemoryRepository<>(Shop::getId);
    }

    @Bean
    public BaseRepository<Purchase> purchaseRepository() {
        return new InMemoryRepository<>(Purchase::getId);
    }

    @Bean
    public BaseRepository<Customer> customerRepository() {
        return new InMemoryRepository<>(Customer::getId);
    }
}