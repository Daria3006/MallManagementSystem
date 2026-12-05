package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.Shop;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class InDatabaseShopRepository extends InDatabaseBaseRepository<Shop> {
    public InDatabaseShopRepository(ShopJpaRepository jpaRepository) {
        super(jpaRepository);
    }

    @Override
    protected String extractId(Shop shop) {
        return shop.getId();
    }
}
