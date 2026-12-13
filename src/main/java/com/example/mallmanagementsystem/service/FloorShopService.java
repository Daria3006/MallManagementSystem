package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.Shop;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FloorShopService {
    private final SalesService salesService;
    private final StructureService structureService;

    public FloorShopService(SalesService salesService, StructureService structureService) {
        this.salesService = salesService;
        this.structureService = structureService;
    }

    public void saveShop(Shop shop) {
        structureService.getFloorById(shop.getFloorId());
        Shop savedShop = salesService.saveShop(shop);
        structureService.addShopToFloor(savedShop);
    }

    public void updateShop(Shop shop) {
        structureService.getFloorById(shop.getFloorId());
        Shop updatedShop = salesService.updateShop(shop);
        structureService.addShopToFloor(updatedShop);
    }

    public void deleteShop(String id) {
        Shop shop = salesService.findShopById(id);

        List<String> purchaseIds = salesService.findAllPurchases().stream()
                .filter(p -> id.equals(p.getShopId()))
                .map(Purchase::getId)
                .toList();
        for (String purchaseId : purchaseIds) {
            salesService.deletePurchase(purchaseId);
        }

        structureService.deleteShopFromFloor(id, shop.getFloorId());
        salesService.deleteShop(id);
    }

    public List<String> getAllFloorIds() {
        return structureService.getFloorAllIds();
    }

    public void savePurchase(Purchase purchase) {
        salesService.savePurchase(purchase);
        Shop updatedShop = salesService.findShopById(purchase.getShopId());
        structureService.addShopToFloor(updatedShop);
    }

    public void updatePurchase(Purchase purchase) {
        Purchase existingPurchase = salesService.findPurchaseById(purchase.getId());
        String oldShopId = existingPurchase.getShopId();

        Purchase updatedPurchase = salesService.updatePurchase(purchase);

        if (oldShopId != null && !oldShopId.equals(updatedPurchase.getShopId())) {
            Shop oldShop = salesService.findShopById(oldShopId);
            structureService.addShopToFloor(oldShop);
        }

        Shop updatedShop = salesService.findShopById(updatedPurchase.getShopId());
        structureService.addShopToFloor(updatedShop);
    }

    public void deletePurchase(String id) {
        Purchase purchase = salesService.findPurchaseById(id);
        String shopId = purchase.getShopId();
        salesService.deletePurchase(id);
        Shop updatedShop = salesService.findShopById(shopId);
        structureService.addShopToFloor(updatedShop);
    }

    public void deleteCustomer(String id) {
        salesService.findCustomerById(id);

        List<String> purchaseIds = salesService.findAllPurchases().stream()
                .filter(p -> id.equals(p.getCustomerId()))
                .map(Purchase::getId)
                .toList();
        for (String purchaseId : purchaseIds) {
            deletePurchase(purchaseId);
        }

        salesService.deleteCustomer(id);
    }
}
