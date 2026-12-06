package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import com.example.mallmanagementsystem.repository.InDatabaseRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("mysql")
public class DatabaseRepositoryConfig {

    @PersistenceContext
    private EntityManager em;

    @Bean
    public BaseRepository<Mall> mallRepository() {
        return new InDatabaseRepository<>(Mall.class, Mall::getId, em);
    }

    @Bean
    public BaseRepository<Floor> floorRepository() {
        return new InDatabaseRepository<>(Floor.class, Floor::getId, em);
    }

    @Bean
    public BaseRepository<Shop> shopRepository() {
        return new InDatabaseRepository<>(Shop.class, Shop::getId, em);
    }

    @Bean
    public BaseRepository<Purchase> purchaseRepository() {
        return new InDatabaseRepository<>(Purchase.class, Purchase::getId, em);
    }

    @Bean
    public BaseRepository<Customer> customerRepository() {
        return new InDatabaseRepository<>(Customer.class, Customer::getId, em);
    }

    @Bean
    public BaseRepository<MaintenanceTask> maintenanceTaskRepository() {
        return new InDatabaseRepository<>(MaintenanceTask.class, MaintenanceTask::getId, em);
    }

    @Bean
    public BaseRepository<ElectricalAsset> electricalAssetRepository() {
        return new InDatabaseRepository<>(ElectricalAsset.class, ElectricalAsset::getId, em);
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository() {
        return new InDatabaseRepository<>(StaffAssignment.class, StaffAssignment::getId, em);
    }

    @Bean
    public BaseRepository<MaintenanceStaff> maintenanceStaffRepository() {
        return new InDatabaseRepository<>(MaintenanceStaff.class, MaintenanceStaff::getId, em);
    }

    @Bean
    public BaseRepository<SecurityStaff> securityStaffRepository() {
        return new InDatabaseRepository<>(SecurityStaff.class, SecurityStaff::getId, em);
    }

}