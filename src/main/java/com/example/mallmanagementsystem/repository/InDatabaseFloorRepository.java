package com.example.mallmanagementsystem.repository;

import com.example.mallmanagementsystem.model.Floor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class InDatabaseFloorRepository extends InDatabaseBaseRepository<Floor> {
    public InDatabaseFloorRepository(FloorJpaRepository jpaRepository) {
        super(jpaRepository);
    }

    @Override
    protected String extractId(Floor floor) {
        return floor.getId();
    }
}
