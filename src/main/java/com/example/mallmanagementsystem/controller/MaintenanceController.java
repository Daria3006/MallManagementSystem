package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.service.ElectricalAssetFloorService;
import com.example.mallmanagementsystem.service.FloorMaintenanceTaskService;
import com.example.mallmanagementsystem.service.MaintenanceService;

import com.example.mallmanagementsystem.service.MaintenanceTaskStaffAssignmentService;
import jakarta.validation.Valid;
import org.hibernate.validator.constraints.pl.REGON;
import org.springframework.boot.task.SimpleAsyncTaskSchedulerBuilder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.List;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceController {
    private final MaintenanceService maintenanceService;
    private final MaintenanceTaskStaffAssignmentService maintenanceTaskStaffAssignmentService;
    private final ElectricalAssetFloorService electricalAssetFloorService;
    private final FloorMaintenanceTaskService floorMaintenanceTaskService;
    private final SimpleAsyncTaskSchedulerBuilder simpleAsyncTaskSchedulerBuilder;

    public MaintenanceController(MaintenanceService maintenanceService, MaintenanceTaskStaffAssignmentService maintenanceTaskStaffAssignmentService, ElectricalAssetFloorService electricalAssetFloorService, FloorMaintenanceTaskService floorMaintenanceTaskService, SimpleAsyncTaskSchedulerBuilder simpleAsyncTaskSchedulerBuilder) {
        this.maintenanceService = maintenanceService;
        this.maintenanceTaskStaffAssignmentService = maintenanceTaskStaffAssignmentService;
        this.electricalAssetFloorService = electricalAssetFloorService;
        this.floorMaintenanceTaskService = floorMaintenanceTaskService;
        this.simpleAsyncTaskSchedulerBuilder = simpleAsyncTaskSchedulerBuilder;
    }

    @GetMapping("/maintenanceTasks")
    public String getAllMaintenanceTasks(@RequestParam(required = false) String description, @RequestParam(required = false) Integer minFloorId, @RequestParam(required = false) MaintenanceTaskStatus status, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String sortDir, Model model) {
        model.addAttribute("maintenanceTasks", maintenanceService.findMaintenanceTask(description, minFloorId, status, sortBy, sortDir));
        model.addAttribute("statuses", MaintenanceTaskStatus.values());
        model.addAttribute("description", description);
        model.addAttribute("minFloorId", minFloorId);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "MaintenanceTask/index";
    }

    @GetMapping("/maintenanceTasks/new")
    public String newMaintenanceTask(Model model) {
        String newId = maintenanceService.getMaintenanceTaskNewId();
        List<String> staffAssignmentsIds = this.maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds();
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();

        model.addAttribute("maintenanceTask", new MaintenanceTask(newId, "", "", MaintenanceTaskStatus.ACTIVE, ""));
        model.addAttribute("isEdit", false);
        model.addAttribute("staffAssignmentsIds", staffAssignmentsIds);
        model.addAttribute("floorIds", floorIds);

        return "MaintenanceTask/form";
    }

    @PostMapping("/maintenanceTasks")
    public String createMaintenanceTask(@Valid @ModelAttribute MaintenanceTask maintenanceTask, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("staffAssignmentsIds", maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds());
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "MaintenanceTask/form";
        }
        try {
            floorMaintenanceTaskService.saveMaintenanceTask(maintenanceTask);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("staffAssignmentsIds", maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds());
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "MaintenanceTask/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Maintenance Task was successfully created");
        return "redirect:/maintenance/maintenanceTasks";
    }

    @PostMapping("/maintenanceTasks/{id}/details")
    public String detailsMaintenanceTask(@PathVariable String id, Model model) {
        MaintenanceTask maintenanceTask = maintenanceService.findMaintenanceTaskById(id);
        Floor floor = floorMaintenanceTaskService.getFloorById(maintenanceTask.getFloorId());
        List<String> shopIds = floorMaintenanceTaskService.getFloorShopsIds(floor);
        List<String> tasksIds = floorMaintenanceTaskService.getFloorMaintenanceTasksAllIds(floor);
        List<String> electricalsIds = floorMaintenanceTaskService.getFloorElectricalAssetsAllIds(floor);
        StaffAssignment staffAssignment = maintenanceTaskStaffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId());
        model.addAttribute("maintenanceTask", maintenanceTask);
        model.addAttribute("shopIds", shopIds);
        model.addAttribute("tasksIds", tasksIds);
        model.addAttribute("electricalsIds", electricalsIds);
        model.addAttribute("floor", floor);
        model.addAttribute("staffAssignment", staffAssignment);
        return "MaintenanceTask/details";
    }

    @GetMapping("/maintenanceTasks/{id}/edit")
    public String updateMaintenanceTask(@PathVariable String id, Model model) {
        List<String> staffAssignmentsIds = this.maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds();
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();
        model.addAttribute("maintenanceTask", maintenanceService.findMaintenanceTaskById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("staffAssignmentsIds", staffAssignmentsIds);
        model.addAttribute("floorIds", floorIds);
        return "MaintenanceTask/form";
    }

    @PostMapping("/maintenanceTasks/{id}/edit")
    public String updateMaintenanceTask(@PathVariable String id, @Valid @ModelAttribute MaintenanceTask maintenanceTask, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        maintenanceTask.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("staffAssignmentsIds", maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds());
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "MaintenanceTask/form";
        }
        try {
            floorMaintenanceTaskService.updateMaintenanceTask(maintenanceTask);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("staffAssignmentsIds", maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds());
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "MaintenanceTask/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Maintenance Task was updated successfully");
        return "redirect:/maintenance/maintenanceTasks";
    }

    @PostMapping("/maintenanceTasks/{id}/delete")
    public String deleteMaintenanceTask(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            floorMaintenanceTaskService.deleteMaintenanceTask(id);
            redirectAttributes.addFlashAttribute("successMessage", "Maintenance Task was removed successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/maintenance/maintenanceTasks";
    }


    @GetMapping("/electricalAssets")
    public String getAllElectricalAssets(@RequestParam(required = false) Integer minFloorId, @RequestParam(required = false) ElectricalAssetType type, @RequestParam(required = false) ElectricalAssetStatus status, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String sortDir, Model model) {
        model.addAttribute("electricalAssets", maintenanceService.findElectricalAsset(minFloorId, type, status, sortBy, sortDir));
        model.addAttribute("types", ElectricalAssetType.values());
        model.addAttribute("statuses", ElectricalAssetStatus.values());
        model.addAttribute("minFloorId", minFloorId);
        model.addAttribute("status", status);
        model.addAttribute("type", type);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "ElectricalAsset/index";
    }

    @GetMapping("/electricalAssets/new")
    public String newElectricalAsset(Model model) {
        String newId = maintenanceService.getElectricalAssetNewId();
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();
        model.addAttribute("electricalAsset", new ElectricalAsset(newId, "", ElectricalAssetType.AC, ElectricalAssetStatus.WORKING));
        model.addAttribute("isEdit", false);
        model.addAttribute("floorIds", floorIds);
        return "ElectricalAsset/form";
    }

    @PostMapping("/electricalAssets")
    public String createElectricalAsset(@Valid @ModelAttribute ElectricalAsset electricalAsset, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "ElectricalAsset/form";
        }
        try {
            electricalAssetFloorService.saveElectricalAsset(electricalAsset);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "ElectricalAsset/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Electrical Asset was added successfully");
        return "redirect:/maintenance/electricalAssets";
    }

    @PostMapping("/electricalAssets/{id}/details")
    public String detailsElectricalAsset(@PathVariable String id, Model model) {
        ElectricalAsset electricalAsset = maintenanceService.findElectricalAssetById(id);
        Floor floor = floorMaintenanceTaskService.getFloorById(electricalAsset.getFloorId());
        List<String> shopIds = floorMaintenanceTaskService.getFloorShopsIds(floor);
        List<String> tasksIds = floorMaintenanceTaskService.getFloorMaintenanceTasksAllIds(floor);
        List<String> electricalsIds = floorMaintenanceTaskService.getFloorElectricalAssetsAllIds(floor);
        model.addAttribute("electricalAsset", electricalAsset);
        model.addAttribute("floor", floor);
        model.addAttribute("shopIds", shopIds);
        model.addAttribute("tasksIds", tasksIds);
        model.addAttribute("electricalsIds", electricalsIds);
        return "ElectricalAsset/details";
    }

    @GetMapping("/electricalAssets/{id}/edit")
    public String updateElectricalAsset(@PathVariable String id, Model model) {
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();
        model.addAttribute("electricalAsset", maintenanceService.findElectricalAssetById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("floorIds", floorIds);
        return "ElectricalAsset/form";
    }

    @PostMapping("/electricalAssets/{id}/edit")
    public String updateElectricalAsset(@PathVariable String id, @Valid @ModelAttribute ElectricalAsset electricalAsset, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        electricalAsset.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "ElectricalAsset/form";
        }
        try {
            electricalAssetFloorService.updateElectricalAsset(electricalAsset);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("floorIds", electricalAssetFloorService.getAllFloorIds());
            return "ElectricalAsset/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Electrical Asset was updated successfully");
        return "redirect:/maintenance/electricalAssets";
    }

    @PostMapping("/electricalAssets/{id}/delete")
    public String deleteElectricalAsset(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            electricalAssetFloorService.deleteElectricalAsset(id);
            redirectAttributes.addFlashAttribute("successMessage", "Electrical Asset was removed successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/maintenance/electricalAssets";
    }
}
