package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.Mall;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MallJpaRepository extends JpaRepository<Mall, String> {
}
