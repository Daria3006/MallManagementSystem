package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.Floor;
import com.example.mallmanagementsystem.model.Mall;
import com.example.mallmanagementsystem.service.StructureService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/structure")
public class StructureController {

    private final StructureService structureService;

    public StructureController(StructureService structureService) {
        this.structureService = structureService;
    }

    @GetMapping("/malls")
    public String getAllMalls(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        model.addAttribute("malls", structureService.findMalls(name, city, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("city", city);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "Mall/index";
    }

    @GetMapping("/malls/{id}/details")
    public String detailsMall(@PathVariable String id, Model model) {
        Mall mall = structureService.getMallById(id);
        model.addAttribute("mall", mall);
        return "Mall/details";
    }

    @GetMapping("/malls/new")
    public String newMall(Model model) {
        List<Mall> malls = structureService.getAllMalls();
        if (malls.isEmpty()) {
            model.addAttribute("mall", new Mall("M1", "", "", new ArrayList<>(), "", 0));
            model.addAttribute("isEdit", false);
        } else {
            model.addAttribute("mall", malls.get(0));
            model.addAttribute("isEdit", true);
        }
        return "Mall/form";
    }

    @PostMapping("/malls")
    public String createMall(
            @Valid @ModelAttribute Mall mall,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "Mall/form";
        }
        try {
            structureService.saveMall(mall);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            return "Mall/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Mall created successfully.");
        return "redirect:/structure/malls";
    }

    @GetMapping("/malls/{id}/edit")
    public String editMall(@PathVariable String id, Model model) {
        Mall mall = structureService.getMallById(id);
        model.addAttribute("mall", mall);
        model.addAttribute("isEdit", true);
        return "Mall/form";
    }

    @PostMapping("/malls/{id}/edit")
    public String updateMall(
            @PathVariable String id,
            @Valid @ModelAttribute Mall mall,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        mall.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "Mall/form";
        }
        try {
            structureService.updateMall(mall);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            return "Mall/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Mall updated successfully.");
        return "redirect:/structure/malls";
    }

    @PostMapping("/malls/{id}/delete")
    public String deleteMall(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            structureService.deleteMall(id);
            redirectAttributes.addFlashAttribute("successMessage", "Mall deleted successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/structure/malls";
    }

    @GetMapping("/floors")
    public String getAllFloors(
            @RequestParam(required = false) Integer minNumber,
            @RequestParam(required = false) Integer maxNumber,
            @RequestParam(required = false) Integer minShops,
            @RequestParam(defaultValue = "number") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        model.addAttribute("floors", structureService.findFloors(minNumber, maxNumber, minShops, sortBy, sortDir));
        model.addAttribute("minNumber", minNumber);
        model.addAttribute("maxNumber", maxNumber);
        model.addAttribute("minShops", minShops);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "Floor/index";
    }

    @GetMapping("/floors/{id}/details")
    public String detailsFloor(@PathVariable String id, Model model) {
        Floor floor = structureService.getFloorById(id);
        model.addAttribute("floor", floor);
        return "Floor/details";
    }

    private String getExistingMallId() {
        List<Mall> malls = structureService.getAllMalls();
        if (malls.isEmpty()) {
            return null;
        }
        return malls.get(0).getId();
    }

    @GetMapping("/floors/new")
    public String newFloor(Model model) {
        String newId = structureService.getFloorNewId();
        model.addAttribute("floor", new Floor(newId, 0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), getExistingMallId()));
        model.addAttribute("isEdit", false);
        return "Floor/form";
    }

    @PostMapping("/floors")
    public String createFloor(
            @Valid @ModelAttribute Floor floor,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "Floor/form";
        }
        try {
            floor.setMallId(getExistingMallId());
            structureService.saveFloor(floor);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            return "Floor/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Floor created successfully.");
        return "redirect:/structure/floors";
    }

    @GetMapping("/floors/{id}/edit")
    public String editFloor(@PathVariable String id, Model model) {
        Floor floor = structureService.getFloorById(id);
        model.addAttribute("floor", floor);
        model.addAttribute("isEdit", true);
        return "Floor/form";
    }

    @PostMapping("/floors/{id}/edit")
    public String updateFloor(
            @PathVariable String id,
            @Valid @ModelAttribute Floor floor,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        floor.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "Floor/form";
        }
        try {
            String mallId = getExistingMallId();
            if (mallId != null) {
                floor.setMallId(mallId);
            }
            structureService.updateFloor(floor);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            return "Floor/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Floor updated successfully.");
        return "redirect:/structure/floors";
    }

    @PostMapping("/floors/{id}/delete")
    public String deleteFloor(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            structureService.deleteFloor(id);
            redirectAttributes.addFlashAttribute("successMessage", "Floor deleted successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/structure/floors";
    }
}