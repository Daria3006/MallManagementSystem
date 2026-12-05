package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.repository.BaseRepository;
import com.example.mallmanagementsystem.repository.InFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("file")
public class FileRepositoryConfig {

    @Bean
    public BaseRepository<MaintenanceTask> maintenanceTaskRepository(@Value("${repository.maintenanceTask.file}") String path) {
        return new InFileRepository<>(MaintenanceTask.class, MaintenanceTask::getId, path);
    }

    @Bean
    public BaseRepository<ElectricalAsset> electricalAssetRepository(@Value("${repository.electricalAsset.file}") String path) {
        return new InFileRepository<>(ElectricalAsset.class, ElectricalAsset::getId, path);
    }

    @Bean
    public BaseRepository<MaintenanceStaff> maintenanceStaffRepository(@Value("${repository.maintenanceStaff.file}") String path) {
        return new InFileRepository<>(MaintenanceStaff.class, MaintenanceStaff::getId, path);
    }

    @Bean
    public BaseRepository<SecurityStaff> securityStaffRepository(@Value("${repository.securityStaff.file}") String path) {
        return new InFileRepository<>(SecurityStaff.class, SecurityStaff::getId, path);
    }

    @Bean
    public BaseRepository<StaffAssignment> staffAssignmentRepository(@Value("${repository.staffAssignment.file}") String path) {
        return new InFileRepository<>(StaffAssignment.class, StaffAssignment::getId, path);
    }

    @Bean
    public BaseRepository<Mall> mallRepository(@Value("${repository.malls.file}") String path) {
        return new InFileRepository<>(Mall.class, Mall::getId, path);
    }

    @Bean
    public BaseRepository<Floor> floorRepository(@Value("${repository.floors.file}") String path) {
        return new InFileRepository<>(Floor.class, Floor::getId, path);
    }

    @Bean
    public BaseRepository<Shop> shopRepository(@Value("${repository.shops.file}") String path) {
        return new InFileRepository<>(Shop.class, Shop::getId, path);
    }

    @Bean
    public BaseRepository<Purchase> purchaseRepository(@Value("${repository.purchases.file}") String path) {
        return new InFileRepository<>(Purchase.class, Purchase::getId, path);
    }

    @Bean
    public BaseRepository<Customer> customerRepository(@Value("${repository.customers.file}") String path) {
        return new InFileRepository<>(Customer.class, Customer::getId, path);
    }
}