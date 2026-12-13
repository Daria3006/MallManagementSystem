package com.example.mallmanagementsystem.service;

import com.example.mallmanagementsystem.model.Customer;
import com.example.mallmanagementsystem.model.PaymentMethod;
import com.example.mallmanagementsystem.model.Purchase;
import com.example.mallmanagementsystem.model.Shop;
import com.example.mallmanagementsystem.repository.BaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;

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

    private static final Map<String, Comparator<Shop>> SHOP_SORT = Map.of(
            "id", Comparator.comparing(Shop::getId, QueryHelper::compareIds),
            "name", Comparator.comparing((Shop s) -> Objects.toString(s.getName(), ""), String.CASE_INSENSITIVE_ORDER),
            "ownerName", Comparator.comparing((Shop s) -> Objects.toString(s.getOwnerName(), ""), String.CASE_INSENSITIVE_ORDER),
            "areaSqm", Comparator.comparingDouble(Shop::getAreaSqm),
            "floorId", Comparator.comparing(Shop::getFloorId, QueryHelper::compareIds),
            "purchasesCount", Comparator.comparingInt((Shop s) -> QueryHelper.listSize(s.getPurchases()))
    );

    public List<Shop> findShops(
            String name,
            String ownerName,
            String floorId,
            Double minArea,
            Double maxArea,
            String sortBy,
            String sortDir
    ) {
        return QueryHelper.filterAndSort(
                shopRepository.findAll(),
                shop -> QueryHelper.containsIgnoreCase(shop.getName(), name)
                        && QueryHelper.containsIgnoreCase(shop.getOwnerName(), ownerName)
                        && QueryHelper.equalsIgnoreCaseOrBlank(shop.getFloorId(), floorId)
                        && QueryHelper.inRange(shop.getAreaSqm(), minArea, maxArea),
                SHOP_SORT,
                sortBy,
                sortDir,
                "id"
        );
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

    private static final Map<String, Comparator<Purchase>> PURCHASE_SORT = Map.of(
            "id", Comparator.comparing(Purchase::getId, QueryHelper::compareIds),
            "customerId", Comparator.comparing(Purchase::getCustomerId, QueryHelper::compareIds),
            "shopId", Comparator.comparing(Purchase::getShopId, QueryHelper::compareIds),
            "amount", Comparator.comparingDouble(Purchase::getAmount),
            "paymentMethod", Comparator.comparing((Purchase p) -> p.getPaymentMethod() != null ? p.getPaymentMethod().name() : "")
    );

    public List<Purchase> findPurchases(
            PaymentMethod paymentMethod,
            Double minAmount,
            Double maxAmount,
            String shopId,
            String customerId,
            String sortBy,
            String sortDir
    ) {
        return QueryHelper.filterAndSort(
                purchaseRepository.findAll(),
                purchase -> (paymentMethod == null || purchase.getPaymentMethod() == paymentMethod)
                        && QueryHelper.inRange(purchase.getAmount(), minAmount, maxAmount)
                        && QueryHelper.equalsIgnoreCaseOrBlank(purchase.getShopId(), shopId)
                        && QueryHelper.equalsIgnoreCaseOrBlank(purchase.getCustomerId(), customerId),
                PURCHASE_SORT,
                sortBy,
                sortDir,
                "id"
        );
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

    private static final Map<String, Comparator<Customer>> CUSTOMER_SORT = Map.of(
            "id", Comparator.comparing(Customer::getId, QueryHelper::compareIds),
            "name", Comparator.comparing((Customer c) -> Objects.toString(c.getName(), ""), String.CASE_INSENSITIVE_ORDER),
            "email", Comparator.comparing((Customer c) -> Objects.toString(c.getEmail(), ""), String.CASE_INSENSITIVE_ORDER),
            "currency", Comparator.comparing((Customer c) -> Objects.toString(c.getCurrency(), ""), String.CASE_INSENSITIVE_ORDER),
            "purchasesCount", Comparator.comparingInt((Customer c) -> QueryHelper.listSize(c.getPurchases()))
    );

    public List<Customer> findCustomers(
            String name,
            String email,
            String currency,
            Integer minPurchases,
            String sortBy,
            String sortDir
    ) {
        return QueryHelper.filterAndSort(
                customerRepository.findAll(),
                customer -> QueryHelper.containsIgnoreCase(customer.getName(), name)
                        && QueryHelper.containsIgnoreCase(customer.getEmail(), email)
                        && QueryHelper.equalsIgnoreCaseOrBlank(customer.getCurrency(), currency)
                        && QueryHelper.inRange(QueryHelper.listSize(customer.getPurchases()), minPurchases, null),
                CUSTOMER_SORT,
                sortBy,
                sortDir,
                "id"
        );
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
