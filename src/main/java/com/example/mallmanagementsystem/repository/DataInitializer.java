package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("memory")
public class DataInitializer implements CommandLineRunner {

    private final BaseRepository<Mall> mallRepo;
    private final BaseRepository<Floor> floorRepo;
    private final BaseRepository<Shop> shopRepo;
    private final BaseRepository<Customer> customerRepo;
    private final BaseRepository<Purchase> purchaseRepo;
    private final BaseRepository<SecurityStaff> securityStaffRepo;
    private final BaseRepository<MaintenanceStaff> maintenanceStaffRepo;
    private final BaseRepository<StaffAssignment> staffAssignmentRepo;
    private final BaseRepository<MaintenanceTask> maintenanceTaskRepo;
    private final BaseRepository<ElectricalAsset> electricalAssetRepo;

    public DataInitializer(BaseRepository<Mall> mallRepo,
                           BaseRepository<Floor> floorRepo,
                           BaseRepository<Shop> shopRepo,
                           BaseRepository<Customer> customerRepo,
                           BaseRepository<Purchase> purchaseRepo,
                           BaseRepository<SecurityStaff> securityStaffRepo,
                           BaseRepository<MaintenanceStaff> maintenanceStaffRepo,
                           BaseRepository<StaffAssignment> staffAssignmentRepo,
                           BaseRepository<MaintenanceTask> maintenanceTaskRepo,
                           BaseRepository<ElectricalAsset> electricalAssetRepo) {
        this.mallRepo = mallRepo;
        this.floorRepo = floorRepo;
        this.shopRepo = shopRepo;
        this.customerRepo = customerRepo;
        this.purchaseRepo = purchaseRepo;
        this.securityStaffRepo = securityStaffRepo;
        this.maintenanceStaffRepo = maintenanceStaffRepo;
        this.staffAssignmentRepo = staffAssignmentRepo;
        this.maintenanceTaskRepo = maintenanceTaskRepo;
        this.electricalAssetRepo = electricalAssetRepo;
    }

    @Override
    public void run(String... args) {
        if (!mallRepo.findAll().isEmpty()) {
            return;
        }

        Mall mall = mallRepo.save(new Mall("M1", "Iulius Mall", "Cluj-Napoca",
                new ArrayList<>(), "Alexandru Vaida Voevod", 53));

        List<Floor> floors = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            floors.add(floorRepo.save(new Floor(String.valueOf(i), i - 1,
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), mall.getId())));
        }
        mall.setFloors(floors);
        mallRepo.update(mall);

        List<Shop> shops = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Shop shop = shopRepo.save(new Shop(String.valueOf(i), new ArrayList<>(),
                    40.0 + i * 5, "Owner " + i, "Shop " + i, String.valueOf(i)));
            shops.add(shop);
            Floor f = floors.get(i - 1);
            f.getShops().add(shop);
            floorRepo.update(f);
        }

        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            customers.add(customerRepo.save(new Customer(String.valueOf(i), new ArrayList<>(),
                    "EUR", "Customer " + i, "customer" + i + "@example.com")));
        }

        PaymentMethod[] methods = PaymentMethod.values();
        for (int i = 1; i <= 10; i++) {
            Purchase p = purchaseRepo.save(new Purchase(String.valueOf(i), String.valueOf(i),
                    String.valueOf(i), 25.0 * i, methods[i % methods.length]));
            Customer c = customers.get(i - 1);
            c.getPurchases().add(p);
            customerRepo.update(c);

            Shop s = shops.get(i - 1);
            s.getPurchases().add(p);
            shopRepo.update(s);
        }

        for (int i = 1; i <= 10; i++) {
            securityStaffRepo.save(new SecurityStaff(String.valueOf(i), "Guard " + i, String.valueOf(100 + i)));
        }

        MaintenanceStaffType[] staffTypes = MaintenanceStaffType.values();
        List<MaintenanceStaff> maintStaff = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            maintStaff.add(maintenanceStaffRepo.save(new MaintenanceStaff(String.valueOf(i),
                    "Technician " + i, new ArrayList<>(), staffTypes[i % staffTypes.length])));
        }

        StaffAssignmentShift[] shifts = StaffAssignmentShift.values();
        for (int i = 1; i <= 10; i++) {
            StaffAssignment a = staffAssignmentRepo.save(new StaffAssignment(String.valueOf(i),
                    String.valueOf(i), shifts[i % shifts.length]));
            MaintenanceStaff ms = maintStaff.get(i - 1);
            ms.addAssignment(a);
            maintenanceStaffRepo.update(ms);
        }

        MaintenanceTaskStatus[] taskStatuses = MaintenanceTaskStatus.values();
        for (int i = 1; i <= 10; i++) {
            MaintenanceTask t = maintenanceTaskRepo.save(new MaintenanceTask(String.valueOf(i),
                    "Inspect floor " + (i - 1), String.valueOf(i),
                    taskStatuses[i % taskStatuses.length], String.valueOf(i)));
            Floor f = floors.get(i - 1);
            f.getTasks().add(t);
            floorRepo.update(f);
        }

        ElectricalAssetType[] assetTypes = ElectricalAssetType.values();
        ElectricalAssetStatus[] assetStatuses = ElectricalAssetStatus.values();
        for (int i = 1; i <= 10; i++) {
            ElectricalAsset e = electricalAssetRepo.save(new ElectricalAsset(String.valueOf(i),
                    String.valueOf(i), assetTypes[i % assetTypes.length],
                    assetStatuses[i % assetStatuses.length]));
            Floor f = floors.get(i - 1);
            f.getElectricals().add(e);
            floorRepo.update(f);
        }
    }
}