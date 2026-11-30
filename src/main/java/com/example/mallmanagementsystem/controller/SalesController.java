package com.example.mallmanagementsystem.controller;

import com.example.mallmanagementsystem.model.Customer;
import com.example.mallmanagementsystem.model.PaymentMethod;
import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.Shop;
import com.example.mallmanagementsystem.service.FloorShopService;
import com.example.mallmanagementsystem.service.SalesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    public String getAllShops(Model model) {
        List<Shop> shops=this.salesService.findAllShops();
        model.addAttribute("shops",shops);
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
        String newId=salesService.getShopNewId();
        List<String> floorIds=floorShopService.getAllFloorIds();
        model.addAttribute("shop",new Shop(newId,new ArrayList<>(),0,"","",""));
        model.addAttribute("floorIds",floorIds);
        model.addAttribute("isEdit",false);
        return "Shop/form";
    }

    @PostMapping("/shops")
    public String createShop(@ModelAttribute Shop shop) {
        floorShopService.saveShop(shop);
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
    public String updateShop(@PathVariable String id, @ModelAttribute Shop shop) {
        shop.setId(id);
        floorShopService.updateShop(shop);
        return "redirect:/sales/shops";
    }

    @PostMapping("/shops/{id}/delete")
    public String deleteShop(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try{
        floorShopService.deleteShop(id);
        }catch(RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage",e.getMessage());
            return "redirect:/sales/shops";
        }
        return "redirect:/sales/shops";
    }

    @GetMapping("/purchases")
    public String getAllPurchases(Model model){
        model.addAttribute("purchases",this.salesService.findAllPurchases());
        return "Purchase/index";
    }

    @GetMapping("/purchases/{id}/details")
    public String detailsPurchase(@PathVariable String id, Model model) {
        Purchase purchase = salesService.findPurchaseById(id);
        model.addAttribute("purchase", purchase);
        return "Purchase/details";
    }

    @GetMapping("/purchases/new")
    public String newPurchase(Model model){
        String newId=salesService.getPurchaseNewId();
        List<String> customerIds=this.salesService.getCustomerAllIds();
        List<String> shopIds=this.salesService.getShopAllIds();
        model.addAttribute("purchase",new Purchase(newId,"","",0, PaymentMethod.CASH));
        model.addAttribute("customerIds",customerIds);
        model.addAttribute("shopIds",shopIds);
        model.addAttribute("isEdit",false);
        return "Purchase/form";
    }

    @PostMapping("/purchases")
    public String createPurchase(@ModelAttribute Purchase purchase) {
        floorShopService.savePurchase(purchase);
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
    public String updatePurchase(@PathVariable String id, @ModelAttribute Purchase purchase) {
        purchase.setId(id);
        floorShopService.updatePurchase(purchase);
        return "redirect:/sales/purchases";
    }

    @PostMapping("/purchases/{id}/delete")
    public String deletePurchase(@PathVariable String id) {
        floorShopService.deletePurchase(id);
        return "redirect:/sales/purchases";
    }

    @GetMapping("/customers")
    public String getAllCustomers(Model model){
        model.addAttribute("customers",this.salesService.findAllCustomers());
        return "Customer/index";
    }

    @GetMapping("/customers/{id}/details")
    public String detailsCustomer(@PathVariable String id, Model model) {
        Customer customer = salesService.findCustomerById(id);
        model.addAttribute("customer", customer);
        return "Customer/details";
    }

    @GetMapping("/customers/new")
    public String newCustomer(Model model){
        String newId=salesService.getCustomerNewId();
        model.addAttribute("customer",new Customer(newId,new ArrayList<>(),"","",""));
        model.addAttribute("isEdit",false);
        return "Customer/form";
    }

    @PostMapping("/customers")
    public String createCustomer(@ModelAttribute Customer customer) {
        salesService.saveCustomer(customer);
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
    public String updateCustomer(@PathVariable String id, @ModelAttribute Customer customer) {
        customer.setId(id);
        salesService.updateCustomer(customer);
        return "redirect:/sales/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try{
        salesService.deleteCustomer(id);
        }catch(RuntimeException e){
            redirectAttributes.addFlashAttribute("errorMessage",e.getMessage());
            return "redirect:/sales/customers";
        }
        return "redirect:/sales/customers";
    }
}
