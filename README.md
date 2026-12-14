# MallManagementSystem

A Java 17 Spring Boot application designed to manage the structure, sales, staff, and maintenance aspects of a single shopping mall.
This project is built using a 4-layer architecture (Model, Repository, Service, and Controller) and supports three profile-based persistence modes: **In-Memory**, **JSON File**, and **MySQL Database** storage.

## Architecture
1. **Model**: Contains JPA-annotated classes for each entity, Jakarta Bean Validation constraints (`@NotBlank`, `@NotNull`, `@Positive`, `@PositiveOrZero`), and Java `enum` types to replace raw strings for attributes with fixed values.
2. **Repository**: Manages data storage and retrieval using a generic `BaseRepository<T>` interface defining standard CRUD operations, paired with `@Profile`-based configuration classes (`MemoryRepositoryConfig`, `FileRepositoryConfig`, `DatabaseRepositoryConfig`) and `DataInitializer`:
   - **In-Memory (`memory` profile)**: Managed using a single generic `InMemoryRepository<T>` class backed by an in-memory `ArrayList` for fast, temporary data handling without a database.   
   - **In-File JSON (`file` profile)**: Implemented using a generic `InFileRepository<T>` class that reads from and writes to dedicated `.json` files in `src/main/resources/data/` for persistent local storage without a database.
   - **MySQL Database (`mysql` profile)**: Implemented using a generic `InDatabaseRepository<T>` class backed by JPA / Hibernate (`EntityManager`) connected to a relational MySQL database.
3. **Service**: Contains the business logic and domain validation rules. The Services are broken down based on functional domain areas:
   - **Structure**: Manages the single `Mall` and its `Floors`.
   - **Sales**: Manages `Shops`, `Purchases`, and `Customers`.
   - **Maintenance**: Manages `ElectricalAssets` and `MaintenanceTasks`.
   - **Staff**: Manages `SecurityStaff`, `MaintenanceStaff`, and `StaffAssignments`.
   - **Orchestrators (`FloorShopService`, `FloorMaintenanceTaskService`, `ElectricalAssetFloorService`, `MaintenanceTaskStaffAssignmentService`)**: Ensure that cross-entity relationships and cascading delete constraints are safely synchronized across repositories.
   - **QueryHelper**: A shared service-layer utility built on Java Streams and `Comparator`s providing case-insensitive text search, exact and range matching, natural ID sorting, combinable filters, and ascending/descending sorting consistently across all three storage modes (`memory`, `file`, and `mysql`).
4. **Controller**: Combines logic with user requests. Each controller handles filter and sort parameters (`sortBy`, `sortDir`), uses `@Valid` and `BindingResult` to validate form submissions, catches business rule violations, and returns structured error feedback to the user.

## Web Features
The frontend user interface is built with `Thymeleaf` and provides a consistent navigation bar across all views:
- **Home Dashboard (`/`)**: Central operations portal displaying the currently active storage mode (`memory`, `file`, or `mysql`) and direct navigation cards organized into four sections: **Building & Structure**, **Retail & Sales**, **Facility Maintenance**, and **Personnel & Shifts**.
- **Standardized CRUD & Detail Views**: Each domain entity provides `index.html` (overview table with action buttons), `details.html` (entity attributes and linked relationships), and `form.html` (shared create/edit form).
- **Combined Filtering & Column Sorting**: Every list view includes a multi-criteria filter bar with a Reset option alongside clickable column headers for ascending/descending sorting that preserve active filters.
- **Safe Editing & Cascading Deletion**: `POST` endpoints handle create, update, and delete actions safely—triggering cascading cleanup of dependent records when needed—while `GET` endpoints serve list, detail, and pre-filled edit views.
- **Unified Form Validation**: All forms use `novalidate` with `@Valid` and `BindingResult`, displaying both field-level validation errors and service-level business errors (`rejectValue`) directly beneath the relevant inputs.

## How to Run and Test
1. Run the main Spring Boot application class (`MallManagementSystemApplication.java`) in your IDE.
2. When prompted in the console, choose your desired storage mode (`1` = Memory, `2` = File/JSON, `3` = MySQL).
3. The embedded Tomcat server will start on port `8080`.
4. Open a web browser and navigate to the test endpoint:
   `http://localhost:8080/hello`
5. The browser will display: `Die Anwendung funktioniert!`
6. Navigate to the **Home Dashboard**: `http://localhost:8080/`
7. Use the Home Dashboard cards, the top navigation bar, or navigate directly to any domain endpoint:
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
8. Use the **Filter** bar, clickable column headers, and the **Create**, **Details**, **Edit**, and **Delete** buttons to manage records across all entities.