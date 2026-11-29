package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.Floor;
import com.example.mallmanagementsystem.model.Mall;
import com.example.mallmanagementsystem.service.StructureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String getAllMalls(Model model) {
        model.addAttribute("malls", structureService.getAllMalls());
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
            model.addAttribute("mall", new Mall("2", "", "", new ArrayList<>(), "", 0));
            model.addAttribute("isEdit", false);
        } else {
            model.addAttribute("mall", malls.get(0));
            model.addAttribute("isEdit", true);
        }
        return "Mall/form";
    }

    @PostMapping("/malls")
    public String createMall(@ModelAttribute Mall mall) {
        structureService.saveMall(mall);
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
    public String updateMall(@PathVariable String id, @ModelAttribute Mall mall) {
        mall.setId(id);
        structureService.updateMall(mall);
        return "redirect:/structure/malls";
    }

    @PostMapping("/malls/{id}/delete")
    public String deleteMall(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            structureService.deleteMall(id);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/structure/malls";
        }
        return "redirect:/structure/malls";
    }

    @GetMapping("/floors")
    public String getAllFloors(Model model) {
        model.addAttribute("floors", structureService.getAllFloors());
        return "Floor/index";
    }

    @GetMapping("/floors/{id}/details")
    public String detailsFloor(@PathVariable String id, Model model) {
        Floor floor = structureService.getFloorById(id);
        model.addAttribute("floor", floor);
        return "Floor/details";
    }

    @GetMapping("/floors/new")
    public String newFloor(Model model) {
        String newId= structureService.getFloorNewId();
        model.addAttribute("floor", new Floor(newId, 0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
        model.addAttribute("isEdit", false);
        return "Floor/form";
    }

    @PostMapping("/floors")
    public String createFloor(@ModelAttribute Floor floor) {
        structureService.saveFloor(floor);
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
    public String updateFloor(@PathVariable String id, @ModelAttribute Floor floor) {
        floor.setId(id);
        structureService.updateFloor(floor);
        return "redirect:/structure/floors";
    }

    @PostMapping("/floors/{id}/delete")
    public String deleteFloor(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            structureService.deleteFloor(id);
        }catch (RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/structure/floors";
        }
        return "redirect:/structure/floors";
    }
}