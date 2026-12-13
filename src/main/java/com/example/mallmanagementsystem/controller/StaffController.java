package com.example.mallmanagementsystem.controller;


import com.example.mallmanagementsystem.model.*;
import com.example.mallmanagementsystem.service.MaintenanceTaskStaffAssignmentService;
import com.example.mallmanagementsystem.service.StaffService;
import jakarta.validation.Valid;
import org.hibernate.validator.constraints.pl.REGON;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
    public String getAllSecurityStaff(@RequestParam(required = false) String name, @RequestParam(required = false) Integer minBadgeNo, @RequestParam(required = false) Integer maxBadgeNo, @RequestParam(defaultValue = "id")String sortBy, @RequestParam(defaultValue = "asc") String sortDir,Model model) {
        model.addAttribute("securityStaff", staffService.findSecurityStaff(name, minBadgeNo, maxBadgeNo, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("minBadgeNo", minBadgeNo);
        model.addAttribute("maxBadgeNo", maxBadgeNo);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "SecurityStaff/index";
    }

    @GetMapping("/securityStaff/new")
    public String newSecurityStaff(Model model) {
        String newId = staffService.getNewSecurityStaffId();
        model.addAttribute("securityStaff", new SecurityStaff(newId, "", ""));
        model.addAttribute("isEdit", false);
        return "SecurityStaff/form";
    }

    @PostMapping("/securityStaff")
    public String createSecurityStaff(@Valid @ModelAttribute SecurityStaff securityStaff, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "SecurityStaff/form";
        }
        try {
            staffService.saveSecurityStaff(securityStaff);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            return "SecurityStaff/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "SecurityStaff has been saved successfully");
        return "redirect:/staff/securityStaff";
    }

    @PostMapping("/securityStaff/{id}/details")
    public String detailsSecurityStaff(@PathVariable String id, Model model) {
        SecurityStaff securityStaff = this.staffService.findSecurityStaffById(id);
        model.addAttribute("securityStaff", securityStaff);
        return "SecurityStaff/details";
    }

    @GetMapping("/securityStaff/{id}/edit")
    public String updateSecurityStaff(@PathVariable String id, Model model) {
        model.addAttribute("securityStaff", staffService.findSecurityStaffById(id));
        model.addAttribute("isEdit", true);
        return "SecurityStaff/form";
    }

    @PostMapping("/securityStaff/{id}/edit")
    public String updateSecurityStaff(@PathVariable String id, @Valid @ModelAttribute SecurityStaff securityStaff, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        securityStaff.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "SecurityStaff/form";
        }
        try {
            staffService.updateSecurityStaff(securityStaff);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            return "SecurityStaff/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "SecurityStaff has been updated successfully");
        return "redirect:/staff/securityStaff";
    }

    @PostMapping("/securityStaff/{id}/delete")
    public String deleteSecurityStaff(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            staffService.deleteSecurityStaff(id);
            redirectAttributes.addFlashAttribute("successMessage", "SecurityStaff has been deleted successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/staff/SecurityStaff";
        }
        return "redirect:/staff/securityStaff";
    }

    @GetMapping("/maintenanceStaff")
    public String getAllMaintenanceStaff(@RequestParam(required = false) String name, @RequestParam(required = false) MaintenanceStaffType type, @RequestParam(required = false) Integer minAssignments, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String sortDir, Model model) {
        model.addAttribute("maintenanceStaff", staffService.findMaintenanceStaff(name, type, minAssignments, sortBy, sortDir));
        model.addAttribute("types", MaintenanceStaffType.values());
        model.addAttribute("name" , name);
        model.addAttribute("type", type);
        model.addAttribute("minAssignments", minAssignments);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "MaintenanceStaff/index";
    }

    @GetMapping("/maintenanceStaff/new")
    public String newMaintenanceStaff(Model model) {
        String newId = staffService.getNewId();
        model.addAttribute("maintenanceStaff", new MaintenanceStaff(newId, "", new ArrayList<>(), MaintenanceStaffType.CLEANING));
        model.addAttribute("isEdit", false);
        return "MaintenanceStaff/form";
    }

    @PostMapping("/maintenanceStaff")
    public String createMaintenanceStaff(@Valid @ModelAttribute MaintenanceStaff maintenanceStaff, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "MaintenanceStaff/form";
        }
        try {
            staffService.saveMaintenanceStaff(maintenanceStaff);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            return "MaintenanceStaff/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "MaintenanceStaff has been created successfully");
        return "redirect:/staff/maintenanceStaff";
    }

    @PostMapping("/maintenanceStaff/{id}/details")
    public String detailsMaintenanceStaff(@PathVariable String id, Model model) {
        MaintenanceStaff maintenanceStaff = staffService.findMaintenanceStaffById(id);
        model.addAttribute("maintenanceStaff", maintenanceStaff);
        return "MaintenanceStaff/details";
    }

    @GetMapping("/maintenanceStaff/{id}/edit")
    public String updateMaintenanceStaff(@PathVariable String id, Model model) {
        model.addAttribute("maintenanceStaff", staffService.findMaintenanceStaffById(id));
        model.addAttribute("isEdit", true);
        return "MaintenanceStaff/form";
    }

    @PostMapping("/maintenanceStaff/{id}/edit")
    public String updateMaintenanceStaff(@PathVariable String id, @Valid @ModelAttribute MaintenanceStaff maintenanceStaff, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        maintenanceStaff.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "MaintenanceStaff/form";
        }
        try {
            staffService.updateMaintenanceStaff(maintenanceStaff);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            return "MaintenanceStaff/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "MaintenanceStaff has been updated successfully");
        return "redirect:/staff/maintenanceStaff";
    }

    @PostMapping("/maintenanceStaff/{id}/delete")
    public String deleteMaintenanceStaff(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            staffService.deleteMaintenanceStaff(id);
            redirectAttributes.addFlashAttribute("successMessage", "MaintenanceStaff has been deleted successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff/maintenanceStaff";
    }

    @GetMapping("/staffAssignments")
    public String getAllStaffAssignments(@RequestParam(required = false) Integer minStaffId, @RequestParam(required = false) Integer maxStaffId, @RequestParam(required = false) StaffAssignmentShift shift, @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String sortDir, Model model) {
        model.addAttribute("staffAssignments", staffService.findStaffAssignment(minStaffId, maxStaffId, shift, sortBy, sortDir));
        model.addAttribute("shifts", StaffAssignmentShift.values());
        model.addAttribute("minStaffId", minStaffId);
        model.addAttribute("maxStaffId", maxStaffId);
        model.addAttribute("shift", shift);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "StaffAssignment/index";
    }

    @GetMapping("/staffAssignments/new")
    public String newStaffAssignment(Model model) {
        String newId = staffService.getStaffAssignmentNewId();
        List<String> maintenanceStaffIds = staffService.getAllMaintenanceStaffIds();

        model.addAttribute("staffAssignment", new StaffAssignment(newId, "", StaffAssignmentShift.MORNING));
        model.addAttribute("isEdit", false);
        model.addAttribute("maintenanceStaffIds", maintenanceStaffIds);

        return "StaffAssignment/form";
    }

    @PostMapping("/staffAssignments")
    public String createStaffAssignment(@Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("maintenanceStaffIds", staffService.getAllMaintenanceStaffIds());
            return "StaffAssignment/form";
        }
        try {
            staffService.saveStaffAssignment(staffAssignment);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("maintenanceStaffIds", staffService.getAllMaintenanceStaffIds());
            model.addAttribute("isEdit", false);
            return "StaffAssignment/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "StaffAssignment has been created successfully");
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
    public String updateStaffAssignment(@PathVariable String id, Model model) {
        List<String> maintenanceStaffIds = staffService.getAllMaintenanceStaffIds();

        model.addAttribute("staffAssignment", staffService.findStaffAssignmentById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("maintenanceStaffIds", maintenanceStaffIds);

        return "StaffAssignment/form";
    }

    @PostMapping("/staffAssignments/{id}/edit")
    public String updateStaffAssignment(@PathVariable String id, @Valid @ModelAttribute StaffAssignment staffAssignment, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        staffAssignment.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("maintenanceStaffIds", staffService.getAllMaintenanceStaffIds());
            return "StaffAssignment/form";
        }
        try {
            staffService.updateStaffAssignment(staffAssignment);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("maintenanceStaffIds", staffService.getAllMaintenanceStaffIds());
            model.addAttribute("isEdit", true);
            return "StaffAssignment/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "StaffAssignment has been updated successfully");
        return "redirect:/staff/staffAssignments";
    }

    @PostMapping("/staffAssignments/{id}/delete")
    public String deleteStaffAssignment(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            maintenanceTaskStaffAssignmentService.deleteStaffAssignment(id);
            redirectAttributes.addFlashAttribute("successMessage", "StaffAssignment has been deleted successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/staff/staffAssignments";
    }
}
