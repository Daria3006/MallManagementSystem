package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopJpaRepository extends JpaRepository<Shop, String> {}
