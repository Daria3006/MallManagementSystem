# MallManagementSystem

A Java Spring Boot application designed to manage the structure, sales, staff, and maintenance aspects of a single shopping mall.
This project is built using a 4-layer architecture (Model, Repository, Service, and Controller) and supports three profile-based persistence modes: **In-Memory**, **JSON File**, and **MySQL Database** storage.

## Architecture
1. **Model**: Contains JPA-annotated classes for each entity, Jakarta Bean Validation constraints (`@NotBlank`, `@NotNull`, `@Positive`, `@PositiveOrZero`), and `Java enum` types to replace raw strings for attributes with fixed values.
2. **Repository**: Manages data storage and retrieval using a generic `BaseRepository<T>` interface defining standard `CRUD` operations, paired with `@Profile`-based configuration classes (`MemoryRepositoryConfig`, `FileRepositoryConfig`, `DatabaseRepositoryConfig`) and `DataInitializer`:
- **In-Memory (`memory` profile)**: Managed using a single generic `InMemoryRepository<T>` class backed by an in-memory map for fast, temporary data handling without a database.
- **In-File JSON (`file` profile)**: Implemented using a generic `InFileRepository<T>` class that reads from and writes to dedicated `.json` files in `src/main/resources/data/` for persistent local storage without a database.
- **MySQL Database (`mysql` profile)**: Implemented using a generic `InDatabaseRepository<T>` class backed by JPA / Hibernate (`EntityManager`) connected to a relational MySQL database.
3. **Service**: Contains the business logic and domain validation rules. The Services are broken down based on functional domain areas:
- **Structure**: Manages the single `mall` and its `floors`.
- **Sales**: Manages `shops`, `purchases`, and `customers`.
- **Maintenance**: Manages `electrical assets` and `tasks`.
- **Staff**: Manages `security staff`, `maintenance staff`, and `staff assignments`.
- **Orchestrators (e.g., `FloorShopService`, `FloorMaintenanceTaskService`, `ElectricalAssetFloorService`, `MaintenanceTaskStaffAssignmentService`)**: Ensure that cross-entity relationships and cascade/delete constraints are safely synchronized across repositories.
4. **Controller**: Combines logic with user requests. Each controller uses `@Valid` and `BindingResult` to validate form submissions, catch business rule violations, and return structured error feedback to the user.

## Web Features
The frontend user interface is built using `Thymeleaf`. Each domain entity utilizes three standard templates (`index.html` for list and delete views, `details.html` for detailed entity and relationship views, and `form.html` for both creation and editing views), providing full **CRUD** functionality.
* **Safe Deletion & Editing**: `POST` mappings handle creation, updates, and deletions safely, while `GET` mappings serve list, details, and pre-filled edit views.
* **Unified Form Validation**: All forms include `novalidate` and bind to `@Valid` model attributes with `BindingResult`, displaying both field validation errors and service-level business errors (`rejectValue`) consistently beneath each form input.

## How to Run and Test
1. Run the main Spring Boot application class (`MallManagementSystemApplication.java`) in your IDE.
2. When prompted in the console, choose your desired storage mode (`1` = Memory, `2` = File/JSON, `3` = MySQL).
3. The embedded Tomcat server will start on port `8080`.
4. Open a web browser and navigate to the test endpoint:
   `http://localhost:8080/hello`
5. The browser will display: `Die Anwendung funktioniert!`
6. Open a web browser and navigate to one of the active domain endpoints to interact with the system:
- **Mall**: `http://localhost:8080/structure/malls`
- **Floor**: `http://localhost:8080/structure/floors`
- **Shops**: `http://localhost:8080/sales/shops`
- **Customers**: `http://localhost:8080/sales/customers`
- **Purchases**: `http://localhost:8080/sales/purchases`
- **Maintenance Task**: `http://localhost:8080/maintenance/maintenanceTasks`
- **Electrical Asset**: `http://localhost:8080/maintenance/electricalAssets`
- **Security Staff**: `http://localhost:8080/staff/securityStaff`
- **Maintenance Staff**: `http://localhost:8080/staff/maintenanceStaff`
- **Staff Assignment**: `http://localhost:8080/staff/staffAssignments`
7. Use the **Create**, **Details**, **Edit**, and **Delete** buttons to manage records across all entities.