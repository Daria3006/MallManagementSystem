package com.example.mallmanagementsystem.controller;


import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.service.MaintenanceTaskStaffAssignmentService;
import com.example.mallmanagementsystem.service.StaffService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/staff")
public class StaffController {
    private final StaffService staffService;
    private final MaintenanceTaskStaffAssignmentService maintenanceTaskStaffAssignmentService;

    public StaffController(MaintenanceTaskStaffAssignmentService maintenanceTaskStaffAssignmentService, StaffService staffService) {
        this.maintenanceTaskStaffAssignmentService = maintenanceTaskStaffAssignmentService;
        this.staffService = staffService;
    }

    @GetMapping("/securityStaff")
    public String getAllSecurityStaff(Model model) {
        List<SecurityStaff> securityStaff = this.staffService.findAllSecurityStaff();
        model.addAttribute("securityStaff", securityStaff);
        return "SecurityStaff/index";
    }

    @GetMapping("/securityStaff/new")
    public String newSecurityStaff(Model model){
        String newId = staffService.getNewSecurityStaffId();
        List<String> securityStaffIDs = staffService.getAllSecurityStaffIds();
        securityStaffIDs.add(0, newId);
        model.addAttribute("securityStaff", new SecurityStaff("", "", ""));
        model.addAttribute("securityStaffIds", securityStaffIDs);
        return "SecurityStaff/form";
    }

    @PostMapping("/securityStaff")
    public String createSecurityStaff(@ModelAttribute SecurityStaff securityStaff) {
        staffService.saveSecurityStaff(securityStaff);
        return "redirect:/staff/securityStaff";
    }

    @PostMapping("/securityStaff/{id}/delete")
    public String deleteSecurityStaff(@PathVariable String id){
        staffService.deleteSecurityStaff(id);
        return "redirect:/staff/securityStaff";
    }

    @GetMapping("/maintenanceStaff")
    public String getAllMaintenanceStaff(Model model) {
        List<MaintenanceStaff> maintenanceStaff = this.staffService.findAllMaintenanceStaff();
        model.addAttribute("maintenanceStaff", maintenanceStaff);
        return "MaintenanceStaff/index";
    }

    @GetMapping("/maintenanceStaff/new")
    public String newMaintenanceStaff(Model model){
        String newId = staffService.getNewId();
        model.addAttribute("maintenanceStaff", new MaintenanceStaff(newId, "", new ArrayList<>(),  MaintenanceStaffType.CLEANING));
        return "MaintenanceStaff/form";
    }

    @PostMapping("/maintenanceStaff")
    public String createMaintenanceStaff(@ModelAttribute MaintenanceStaff maintenanceStaff, @RequestParam(defaultValue = "false") boolean edit) {
        if(!edit) {
            staffService.saveMaintenanceStaff(maintenanceStaff);
        }
        else{
            staffService.updateMaintenanceStaff(maintenanceStaff);
        }
        return "redirect:/staff/maintenanceStaff";
    }

    @PostMapping("/maintenanceStaff/{id}/details")
    public String detailsMaintenanceStaff(@PathVariable String id, Model model) {
        MaintenanceStaff maintenanceStaff = staffService.findMaintenanceStaffById(id);
        model.addAttribute("maintenanceStaff", maintenanceStaff);
        return "MaintenanceStaff/details";
    }

    @GetMapping("/maintenanceStaff/{id}/edit")
    public String updateMaintenanceStaff(@PathVariable String id, Model model){
        model.addAttribute("maintenanceStaff", staffService.findMaintenanceStaffById(id));
        model.addAttribute("isEdit", true);
        return "MaintenanceStaff/form";
    }

    @PostMapping("/maintenanceStaff/{id}/delete")
    public String deleteMaintenanceStaff(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try{
            staffService.deleteMaintenanceStaff(id);
        }
        catch(RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff/maintenanceStaff";
    }

    @GetMapping("/staffAssignments")
    public String getAllStaffAssignments(Model model) {
        List<StaffAssignment> staffAssignments = this.staffService.findAllStaffAssignment();
        model.addAttribute("staffAssignments", staffAssignments);
        return "StaffAssignment/index";
    }

    @GetMapping("/staffAssignments/new")
    public String newStaffAssignment(Model model){
        String newId = staffService.getStaffAssignmentNewId();
        List<String> maintenanceStaffIds = staffService.getAllMaintenanceStaffIds();

        model.addAttribute("staffAssignment", new StaffAssignment(newId, "", StaffAssignmentShift.MORNING));
        model.addAttribute("isEdit", false);
        model.addAttribute("maintenanceStaffIds", maintenanceStaffIds);

        return "StaffAssignment/form";
    }

    @PostMapping("/staffAssignments")
    public String createStaffAssignment(@ModelAttribute StaffAssignment staffAssignment, @RequestParam(defaultValue = "false") boolean edit) {
        if(!edit) {
            staffService.saveStaffAssignment(staffAssignment);
        }
        else{
            staffService.updateStaffAssignment(staffAssignment);
        }
        return "redirect:/staff/staffAssignments";
    }

    @PostMapping("/staffAssignments/{id}/details")
    public String detailsStaffAssignments(@PathVariable String id, Model model) {
        StaffAssignment staffAssignment = staffService.findStaffAssignmentById(id);
        MaintenanceStaff maintenanceStaff = staffService.findMaintenanceStaffById(staffAssignment.getStaffId());
        model.addAttribute("staffAssignment", staffAssignment);
        model.addAttribute("maintenanceStaff", maintenanceStaff);
        return "StaffAssignment/details";
    }

    @GetMapping("/staffAssignments/{id}/edit")
    public String updateStaffAssignment(@PathVariable String id, Model model){
        List<String> maintenanceStaffIds = staffService.getAllMaintenanceStaffIds();

        model.addAttribute("staffAssignment", staffService.findStaffAssignmentById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("maintenanceStaffIds", maintenanceStaffIds);

        return "StaffAssignment/form";
    }

    @PostMapping("/staffAssignments/{id}/delete")
    public String deleteStaffAssignment(@PathVariable String id, RedirectAttributes redirectAttributes){
        try {
            maintenanceTaskStaffAssignmentService.deleteStaffAssignment(id);
        }
        catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff/staffAssignments";
    }
}
