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
            floors.add(floorRepo.save(new Floor(String.valueOf(i), i,
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), mall.getId())));
        }
        mall.setFloors(floors);
        mallRepo.update(mall);

        // Varied distribution: floors have 0..3 shops
        int[] shopFloorIdx = {0, 0, 0, 1, 1, 2, 2, 3, 4, 5};
        List<Shop> shops = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Floor f = floors.get(shopFloorIdx[i - 1]);
            Shop shop = shopRepo.save(new Shop(String.valueOf(i), new ArrayList<>(),
                    45.0 + i * 25, "Owner " + i, "Shop " + i, f.getId()));
            shops.add(shop);
            f.getShops().add(shop);
            floorRepo.update(f);
        }

        String[] currencies = {"RON", "EUR", "USD", "GBP"};
        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            customers.add(customerRepo.save(new Customer(String.valueOf(i), new ArrayList<>(),
                    currencies[i % currencies.length], "Customer " + i, "customer" + i + "@example.com")));
        }

        // Varied distribution: customers and shops have 0..3 purchases
        int[] purchaseCustomerIdx = {0, 0, 0, 1, 1, 2, 3, 4, 5, 6};
        int[] purchaseShopIdx = {0, 0, 1, 1, 1, 2, 3, 4, 5, 6};
        PaymentMethod[] methods = PaymentMethod.values();
        for (int i = 1; i <= 10; i++) {
            Customer c = customers.get(purchaseCustomerIdx[i - 1]);
            Shop s = shops.get(purchaseShopIdx[i - 1]);
            Purchase p = purchaseRepo.save(new Purchase(String.valueOf(i), c.getId(),
                    s.getId(), 25.0 * i, methods[i % methods.length]));
            c.getPurchases().add(p);
            customerRepo.update(c);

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

        // Varied distribution: technicians have 0..3 assignments
        int[] assignmentStaffIdx = {0, 0, 0, 1, 1, 2, 3, 4, 5, 6};
        StaffAssignmentShift[] shifts = StaffAssignmentShift.values();
        for (int i = 1; i <= 10; i++) {
            MaintenanceStaff ms = maintStaff.get(assignmentStaffIdx[i - 1]);
            StaffAssignment a = staffAssignmentRepo.save(new StaffAssignment(String.valueOf(i),
                    ms.getId(), shifts[i % shifts.length]));
            ms.addAssignment(a);
            maintenanceStaffRepo.update(ms);
        }

        MaintenanceTaskStatus[] taskStatuses = MaintenanceTaskStatus.values();
        for (int i = 1; i <= 10; i++) {
            Floor f = floors.get((i - 1) % 6);
            MaintenanceTask t = maintenanceTaskRepo.save(new MaintenanceTask(String.valueOf(i),
                    "Inspect floor " + f.getNumber(), f.getId(),
                    taskStatuses[i % taskStatuses.length], String.valueOf(i)));
            f.getTasks().add(t);
            floorRepo.update(f);
        }

        ElectricalAssetType[] assetTypes = ElectricalAssetType.values();
        ElectricalAssetStatus[] assetStatuses = ElectricalAssetStatus.values();
        for (int i = 1; i <= 10; i++) {
            Floor f = floors.get((i - 1) % 7);
            ElectricalAsset e = electricalAssetRepo.save(new ElectricalAsset(String.valueOf(i),
                    f.getId(), assetTypes[i % assetTypes.length],
                    assetStatuses[i % assetStatuses.length]));
            f.getElectricals().add(e);
            floorRepo.update(f);
        }
    }
}