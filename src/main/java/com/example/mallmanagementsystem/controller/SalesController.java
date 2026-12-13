package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.Customer;
import com.example.mallmanagementsystem.model.PaymentMethod;
import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.Shop;
import com.example.mallmanagementsystem.service.FloorShopService;
import com.example.mallmanagementsystem.service.SalesService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/sales")
public class SalesController {
    private final SalesService salesService;
    private final FloorShopService floorShopService;

    public SalesController(SalesService salesService, FloorShopService floorShopService) {
        this.salesService = salesService;
        this.floorShopService = floorShopService;
    }

    @GetMapping("/shops")
    public String getAllShops(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String ownerName,
            @RequestParam(required = false) String floorId,
            @RequestParam(required = false) Double minArea,
            @RequestParam(required = false) Double maxArea,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        List<Shop> shops = salesService.findShops(name, ownerName, floorId, minArea, maxArea, sortBy, sortDir);
        model.addAttribute("shops", shops);
        model.addAttribute("floorIds", floorShopService.getAllFloorIds());
        model.addAttribute("name", name);
        model.addAttribute("ownerName", ownerName);
        model.addAttribute("floorId", floorId);
        model.addAttribute("minArea", minArea);
        model.addAttribute("maxArea", maxArea);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "Shop/index";
    }

    @GetMapping("/shops/{id}/details")
    public String detailsShop(@PathVariable String id, Model model) {
        Shop shop = salesService.findShopById(id);
        model.addAttribute("shop", shop);
        return "Shop/details";
    }

    @GetMapping("/shops/new")
    public String newShop(Model model) {
        String newId = salesService.getShopNewId();
        List<String> floorIds = floorShopService.getAllFloorIds();
        model.addAttribute("shop", new Shop(newId, new ArrayList<>(), 0, "", "", ""));
        model.addAttribute("floorIds", floorIds);
        model.addAttribute("isEdit", false);
        return "Shop/form";
    }

    @PostMapping("/shops")
    public String createShop(
            @Valid @ModelAttribute Shop shop,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("floorIds", floorShopService.getAllFloorIds());
            model.addAttribute("isEdit", false);
            return "Shop/form";
        }
        try {
            floorShopService.saveShop(shop);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("floorIds", floorShopService.getAllFloorIds());
            model.addAttribute("isEdit", false);
            return "Shop/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Shop created successfully.");
        return "redirect:/sales/shops";
    }

    @GetMapping("/shops/{id}/edit")
    public String editShop(@PathVariable String id, Model model) {
        Shop shop = salesService.findShopById(id);
        List<String> floorIds = floorShopService.getAllFloorIds();
        model.addAttribute("shop", shop);
        model.addAttribute("floorIds", floorIds);
        model.addAttribute("isEdit", true);
        return "Shop/form";
    }

    @PostMapping("/shops/{id}/edit")
    public String updateShop(
            @PathVariable String id,
            @Valid @ModelAttribute Shop shop,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        shop.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("floorIds", floorShopService.getAllFloorIds());
            model.addAttribute("isEdit", true);
            return "Shop/form";
        }
        try {
            floorShopService.updateShop(shop);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("floorIds", floorShopService.getAllFloorIds());
            model.addAttribute("isEdit", true);
            return "Shop/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Shop updated successfully.");
        return "redirect:/sales/shops";
    }

    @PostMapping("/shops/{id}/delete")
    public String deleteShop(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            floorShopService.deleteShop(id);
            redirectAttributes.addFlashAttribute("successMessage", "Shop deleted successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/sales/shops";
    }

    // ==================== PURCHASES ====================

    @GetMapping("/purchases")
    public String getAllPurchases(
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) String shopId,
            @RequestParam(required = false) String customerId,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        List<Purchase> purchases = salesService.findPurchases(
                paymentMethod, minAmount, maxAmount, shopId, customerId, sortBy, sortDir
        );
        model.addAttribute("purchases", purchases);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("shopIds", salesService.getShopAllIds());
        model.addAttribute("customerIds", salesService.getCustomerAllIds());
        model.addAttribute("paymentMethod", paymentMethod);
        model.addAttribute("minAmount", minAmount);
        model.addAttribute("maxAmount", maxAmount);
        model.addAttribute("shopId", shopId);
        model.addAttribute("customerId", customerId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "Purchase/index";
    }

    @GetMapping("/purchases/{id}/details")
    public String detailsPurchase(@PathVariable String id, Model model) {
        Purchase purchase = salesService.findPurchaseById(id);
        model.addAttribute("purchase", purchase);
        return "Purchase/details";
    }

    @GetMapping("/purchases/new")
    public String newPurchase(Model model) {
        String newId = salesService.getPurchaseNewId();
        List<String> customerIds = this.salesService.getCustomerAllIds();
        List<String> shopIds = this.salesService.getShopAllIds();
        model.addAttribute("purchase", new Purchase(newId, "", "", 0, PaymentMethod.CASH));
        model.addAttribute("customerIds", customerIds);
        model.addAttribute("shopIds", shopIds);
        model.addAttribute("isEdit", false);
        return "Purchase/form";
    }

    @PostMapping("/purchases")
    public String createPurchase(
            @Valid @ModelAttribute Purchase purchase,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("customerIds", salesService.getCustomerAllIds());
            model.addAttribute("shopIds", salesService.getShopAllIds());
            model.addAttribute("isEdit", false);
            return "Purchase/form";
        }
        try {
            floorShopService.savePurchase(purchase);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("customerIds", salesService.getCustomerAllIds());
            model.addAttribute("shopIds", salesService.getShopAllIds());
            model.addAttribute("isEdit", false);
            return "Purchase/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Purchase created successfully.");
        return "redirect:/sales/purchases";
    }

    @GetMapping("/purchases/{id}/edit")
    public String editPurchase(@PathVariable String id, Model model) {
        Purchase purchase = salesService.findPurchaseById(id);
        List<String> customerIds = this.salesService.getCustomerAllIds();
        List<String> shopIds = this.salesService.getShopAllIds();
        model.addAttribute("purchase", purchase);
        model.addAttribute("customerIds", customerIds);
        model.addAttribute("shopIds", shopIds);
        model.addAttribute("isEdit", true);
        return "Purchase/form";
    }

    @PostMapping("/purchases/{id}/edit")
    public String updatePurchase(
            @PathVariable String id,
            @Valid @ModelAttribute Purchase purchase,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        purchase.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("customerIds", salesService.getCustomerAllIds());
            model.addAttribute("shopIds", salesService.getShopAllIds());
            model.addAttribute("isEdit", true);
            return "Purchase/form";
        }
        try {
            floorShopService.updatePurchase(purchase);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("customerIds", salesService.getCustomerAllIds());
            model.addAttribute("shopIds", salesService.getShopAllIds());
            model.addAttribute("isEdit", true);
            return "Purchase/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Purchase updated successfully.");
        return "redirect:/sales/purchases";
    }

    @PostMapping("/purchases/{id}/delete")
    public String deletePurchase(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            floorShopService.deletePurchase(id);
            redirectAttributes.addFlashAttribute("successMessage", "Purchase deleted successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/sales/purchases";
    }

    // ==================== CUSTOMERS ====================

    @GetMapping("/customers")
    public String getAllCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) Integer minPurchases,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model
    ) {
        List<Customer> customers = salesService.findCustomers(name, email, currency, minPurchases, sortBy, sortDir);
        model.addAttribute("customers", customers);
        model.addAttribute("name", name);
        model.addAttribute("email", email);
        model.addAttribute("currency", currency);
        model.addAttribute("minPurchases", minPurchases);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "Customer/index";
    }

    @GetMapping("/customers/{id}/details")
    public String detailsCustomer(@PathVariable String id, Model model) {
        Customer customer = salesService.findCustomerById(id);
        model.addAttribute("customer", customer);
        return "Customer/details";
    }

    @GetMapping("/customers/new")
    public String newCustomer(Model model) {
        String newId = salesService.getCustomerNewId();
        model.addAttribute("customer", new Customer(newId, new ArrayList<>(), "", "", ""));
        model.addAttribute("isEdit", false);
        return "Customer/form";
    }

    @PostMapping("/customers")
    public String createCustomer(
            @Valid @ModelAttribute Customer customer,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "Customer/form";
        }
        try {
            salesService.saveCustomer(customer);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", false);
            return "Customer/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Customer created successfully.");
        return "redirect:/sales/customers";
    }

    @GetMapping("/customers/{id}/edit")
    public String editCustomer(@PathVariable String id, Model model) {
        Customer customer = salesService.findCustomerById(id);
        model.addAttribute("customer", customer);
        model.addAttribute("isEdit", true);
        return "Customer/form";
    }

    @PostMapping("/customers/{id}/edit")
    public String updateCustomer(
            @PathVariable String id,
            @Valid @ModelAttribute Customer customer,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        customer.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "Customer/form";
        }
        try {
            salesService.updateCustomer(customer);
        } catch (RuntimeException e) {
            result.reject("businessError", e.getMessage());
            model.addAttribute("isEdit", true);
            return "Customer/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Customer updated successfully.");
        return "redirect:/sales/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            floorShopService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer and associated purchases deleted successfully.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/sales/customers";
    }
}