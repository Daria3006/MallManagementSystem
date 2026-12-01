package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.Mall;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
@Primary
public class InDatabaseMallRepository extends InDatabaseBaseRepository<Mall> {
    public InDatabaseMallRepository(MallJpaRepository jpaRepository) {
        super(jpaRepository);
    }

    @Override
    protected String extractId(Mall mall) {
        return mall.getId();
    }
}