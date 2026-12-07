package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.Customer;
import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.Shop;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SalesService {
    private final BaseRepository<Shop> shopRepository;
    private final BaseRepository<Purchase> purchaseRepository;
    private final BaseRepository<Customer> customerRepository;

    public SalesService(BaseRepository<Shop> shopRepository, BaseRepository<Purchase> purchaseRepository, BaseRepository<Customer> customerRepository) {
        this.shopRepository = shopRepository;
        this.purchaseRepository = purchaseRepository;
        this.customerRepository = customerRepository;
    }

    public Shop saveShop(Shop shop) {
        if (shopRepository.findById(shop.getId()) != null) {
            throw new RuntimeException("Shop with ID " + shop.getId() + " already exists.");
        }
        if (shop.getPurchases() == null) {
            shop.setPurchases(new ArrayList<>());
        }
        return shopRepository.save(shop);
    }

    public Shop updateShop(Shop shop) {
        Shop existingShop = this.findShopById(shop.getId());
        if (existingShop.getPurchases() != null) {
            shop.setPurchases(existingShop.getPurchases());
        } else {
            shop.setPurchases(new ArrayList<>());
        }
        return shopRepository.update(shop);
    }

    public List<Shop> findAllShops() {
        return shopRepository.findAll();
    }

    public Shop findShopById(String id) {
        Shop shop = shopRepository.findById(id);
        if (shop == null) {
            throw new RuntimeException("Shop with ID " + id + " not found.");
        }
        return shop;
    }

    public void deleteShop(String id) {
        if (isShopUsed(id)) {
            throw new RuntimeException("Shop with ID " + id + " is already used.");
        }
        Shop shop = shopRepository.findById(id);
        if (shop == null) {
            throw new RuntimeException("Cannot delete: Shop with ID " + id + " not found.");
        }
        shopRepository.delete(id);
    }

    public String getShopNewId() {
        return shopRepository.getNewId();
    }

    public Purchase savePurchase(Purchase purchase) {
        if (purchaseRepository.findById(purchase.getId()) != null) {
            throw new RuntimeException("Purchase with ID " + purchase.getId() + " already exists.");
        }
        this.findCustomerById(purchase.getCustomerId());
        this.findShopById(purchase.getShopId());
        Purchase saved = purchaseRepository.save(purchase);
        addPurchaseToCustomer(saved);
        addPurchaseToShop(saved);
        return saved;
    }

    public Purchase updatePurchase(Purchase purchase) {
        Purchase existingPurchase = this.findPurchaseById(purchase.getId());
        this.findCustomerById(purchase.getCustomerId());
        this.findShopById(purchase.getShopId());

        deletePurchaseFromCustomer(existingPurchase);
        deletePurchaseFromShop(existingPurchase);
        Purchase updated = purchaseRepository.update(purchase);
        addPurchaseToCustomer(updated);
        addPurchaseToShop(updated);
        return updated;
    }

    public List<Purchase> findAllPurchases() {
        return purchaseRepository.findAll();
    }

    public Purchase findPurchaseById(String id) {
        Purchase purchase = purchaseRepository.findById(id);
        if (purchase == null) {
            throw new RuntimeException("Purchase with ID " + id + " not found.");
        }
        return purchase;
    }

    public void deletePurchase(String id) {
        Purchase purchase = purchaseRepository.findById(id);
        if (purchase == null) {
            throw new RuntimeException("Cannot delete: Purchase with ID " + id + " not found.");
        }

        deletePurchaseFromCustomer(purchase);
        deletePurchaseFromShop(purchase);

        purchaseRepository.delete(id);
    }

    public Customer saveCustomer(Customer customer) {
        if (customerRepository.findById(customer.getId()) != null) {
            throw new RuntimeException("Customer with ID " + customer.getId() + " already exists.");
        }
        validateCustomerEmailUnique(customer);
        if (customer.getPurchases() == null) {
            customer.setPurchases(new ArrayList<>());
        }
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Customer customer) {
        validateCustomerEmailUnique(customer);
        Customer existingCustomer = this.findCustomerById(customer.getId());
        if (existingCustomer.getPurchases() != null) {
            customer.setPurchases(existingCustomer.getPurchases());
        } else {
            customer.setPurchases(new ArrayList<>());
        }
        return customerRepository.update(customer);
    }

    public List<Customer> findAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer findCustomerById(String id) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new RuntimeException("Customer with ID " + id + " not found.");
        }
        return customer;
    }

    public void deleteCustomer(String id) {
        if (this.isCustomerUsed(id)) {
            throw new RuntimeException("Cannot delete: Customer with ID " + id + " is used.");
        }
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            throw new RuntimeException("Cannot delete: Customer with ID " + id + " not found.");
        }
        customerRepository.delete(id);
    }

    public String getCustomerNewId() {
        return customerRepository.getNewId();
    }

    public String getPurchaseNewId() {
        return purchaseRepository.getNewId();
    }

    private void validateCustomerEmailUnique(Customer customer) {
        boolean exists = customerRepository.findAll().stream()
                .anyMatch(c -> !c.getId().equals(customer.getId())
                        && c.getEmail() != null
                        && c.getEmail().equalsIgnoreCase(customer.getEmail()));
        if (exists) {
            throw new RuntimeException("A customer with email '" + customer.getEmail() + "' already exists.");
        }
    }

    public List<String> getPurchaseAllIds() {
        return purchaseRepository.getAllIds();
    }

    public List<String> getShopAllIds() {
        return shopRepository.getAllIds();
    }

    public List<String> getCustomerAllIds() {
        return customerRepository.getAllIds();
    }

    public boolean isCustomerUsed(String id) {
        for (Purchase purchase : purchaseRepository.findAll()) {
            if (purchase.getCustomerId() != null && purchase.getCustomerId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public boolean isShopUsed(String id) {
        for (Purchase purchase : purchaseRepository.findAll()) {
            if (purchase.getShopId() != null && purchase.getShopId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public void addPurchaseToCustomer(Purchase purchase) {
        Customer customer = this.findCustomerById(purchase.getCustomerId());
        if (customer.getPurchases() == null) {
            customer.setPurchases(new ArrayList<>());
        }
        customer.getPurchases().removeIf(p -> p.getId().equals(purchase.getId()));
        customer.getPurchases().add(purchase);
        customerRepository.update(customer);
    }

    public void addPurchaseToShop(Purchase purchase) {
        Shop shop = this.findShopById(purchase.getShopId());
        if (shop.getPurchases() == null) {
            shop.setPurchases(new ArrayList<>());
        }
        shop.getPurchases().removeIf(p -> p.getId().equals(purchase.getId()));
        shop.getPurchases().add(purchase);
        shopRepository.update(shop);
    }

    public void deletePurchaseFromCustomer(Purchase purchase) {
        Customer customer = customerRepository.findById(purchase.getCustomerId());
        if (customer != null && customer.getPurchases() != null) {
            customer.getPurchases().removeIf(p -> p.getId().equals(purchase.getId()));
            customerRepository.update(customer);
        }
    }

    public void deletePurchaseFromShop(Purchase purchase) {
        Shop shop = shopRepository.findById(purchase.getShopId());
        if (shop != null && shop.getPurchases() != null) {
            shop.getPurchases().removeIf(p -> p.getId().equals(purchase.getId()));
            shopRepository.update(shop);
        }
    }


}
