package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.service.ElectricalAssetFloorService;
import com.example.mallmanagementsystem.service.FloorMaintenanceTaskService;
import com.example.mallmanagementsystem.service.MaintenanceService;

import com.example.mallmanagementsystem.service.MaintenanceTaskStaffAssignmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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

    public MaintenanceController(MaintenanceService maintenanceService, MaintenanceTaskStaffAssignmentService maintenanceTaskStaffAssignmentService, ElectricalAssetFloorService electricalAssetFloorService, FloorMaintenanceTaskService floorMaintenanceTaskService) {
        this.maintenanceService = maintenanceService;
        this.maintenanceTaskStaffAssignmentService = maintenanceTaskStaffAssignmentService;
        this.electricalAssetFloorService = electricalAssetFloorService;
        this.floorMaintenanceTaskService = floorMaintenanceTaskService;
    }

    @GetMapping("/maintenanceTasks")
    public String getAllMaintenanceTasks(Model model) {
        List<MaintenanceTask> maintenanceTasks = this.maintenanceService.findAllMaintenanceTask();
        model.addAttribute("maintenanceTasks", maintenanceTasks);
        model.addAttribute("details", false);
        return "MaintenanceTask/index";
    }

    @GetMapping("/maintenanceTasks/new")
    public String newMaintenanceTask(Model model){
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
    public String createMaintenanceTask(@ModelAttribute MaintenanceTask maintenanceTask, @RequestParam(defaultValue = "false") boolean edit) {
        if(!edit) {
            maintenanceService.saveMaintenanceTask(maintenanceTask);
        }
        else{
            maintenanceService.updateMaintenanceTask(maintenanceTask);
        }
        return "redirect:/maintenance/maintenanceTasks";
    }

    @PostMapping("/maintenanceTasks/{id}/details")
    public String detailsMaintenanceTask(@PathVariable String id, Model model) {
        MaintenanceTask maintenanceTask = maintenanceService.findMaintenanceTaskById(id);
        List<String> maintenanceTasksIds = floorMaintenanceTaskService.getFloorMaintenanceTasksAllIds(floorMaintenanceTaskService.getFloorById(maintenanceTask.getFloorId()));
        List<String> electricalAssetsIds = floorMaintenanceTaskService.getFloorElectricalAssetsAllIds(floorMaintenanceTaskService.getFloorById(maintenanceTask.getFloorId()));
        List<String> shopsIds = floorMaintenanceTaskService.getFloorShopsIds(floorMaintenanceTaskService.getFloorById(maintenanceTask.getFloorId()));
        model.addAttribute("maintenanceTask", maintenanceTask);
        model.addAttribute("staffAssignment", maintenanceTaskStaffAssignmentService.getStaffAssignmentById(maintenanceTask.getAssignmentId()));
        model.addAttribute("floor", floorMaintenanceTaskService.getFloorById(maintenanceTask.getFloorId()));
        model.addAttribute("maintenanceTasksIds", maintenanceTasksIds);
        model.addAttribute("electricalAssetsIds", electricalAssetsIds);
        model.addAttribute("shopsIds", shopsIds);
        model.addAttribute("details", true);
        return "MaintenanceTask/index";
    }

    @PostMapping("/maintenanceTasks/{id}/update")
    public String updateMaintenanceTask(@PathVariable String id, Model model){
        List<String> staffAssignmentsIds = this.maintenanceTaskStaffAssignmentService.getStaffAssignmentAllIds();
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();
        model.addAttribute("maintenanceTask", maintenanceService.findMaintenanceTaskById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("staffAssignmentsIds", staffAssignmentsIds);
        model.addAttribute("floorIds", floorIds);
        return "MaintenanceTask/form";
    }

    @PostMapping("/maintenanceTasks/{id}/delete")
    public String deleteMaintenanceTask(@PathVariable String id){
        floorMaintenanceTaskService.deleteMaintenanceTask(id);
        return "redirect:/maintenance/maintenanceTasks";
    }


    @GetMapping("/electricalAssets")
    public String getAllElectricalAssets(Model model) {
        List<ElectricalAsset> electricalAssets = this.maintenanceService.findAllElectricalAsset();
        model.addAttribute("electricalAssets", electricalAssets);
        return "ElectricalAsset/index";
    }

    @GetMapping("/electricalAssets/new")
    public String newElectricalAsset(Model model){
        String newId = maintenanceService.getElectricalAssetNewId();
        List<String> electricalAssetsIds = this.maintenanceService.getElectricalAssetAllIds();
        List<String> floorIds = this.electricalAssetFloorService.getAllFloorIds();
        electricalAssetsIds.add(0, newId);
        model.addAttribute("electricalAsset", new ElectricalAsset("", "", ElectricalAssetType.AC, ElectricalAssetStatus.WORKING));
        model.addAttribute("electricalAssetsIds", electricalAssetsIds);
        model.addAttribute("floorIds", floorIds);
        return "ElectricalAsset/form";
    }

    @PostMapping("/electricalAssets")
    public String createElectricalAsset(@ModelAttribute ElectricalAsset electricalAsset){
        electricalAssetFloorService.saveElectricalAsset(electricalAsset);
        return "redirect:/maintenance/electricalAssets";
    }

    @PostMapping("/electricalAssets/{id}/delete")
    public String deleteElectricalAsset(@PathVariable String id, RedirectAttributes redirectAttributes){
        try{
            electricalAssetFloorService.deleteElectricalAsset(id);
        } catch(RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/maintenance/electricalAssets";
    }
}
