package com.example.mallmanagementsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;

public abstract class InDatabaseBaseRepository<T> implements BaseRepository<T> {
    protected final JpaRepository<T, String> jpaRepository;

    public InDatabaseBaseRepository(JpaRepository<T, String> jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public T save(T entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public T update(T entity) {
        String id = extractId(entity);
        if (id == null || !jpaRepository.existsById(id)) {
            throw new RuntimeException("Cannot update: Entity with ID " + id + " not found.");
        }
        return jpaRepository.save(entity);
    }

    @Override
    public List<T> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public T findById(String id) {
        if (id == null) {
            return null;
        }
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public void delete(String id) {
        if (id != null) {
            jpaRepository.deleteById(id);
        }
    }

    protected abstract String extractId(T entity);

    @Override
    public String getNewId() {
        int newId = 1;
        List<String> ids = this.getAllIds();
        while (ids.contains(String.valueOf(newId))) {
            newId++;
        }
        return String.valueOf(newId);
    }

    @Override
    public List<String> getAllIds() {
        List<T> entities = findAll();
        List<String> ids = new ArrayList<>();
        for (T entity : entities) {
            ids.add(extractId(entity));
        }
        return ids;
    }
}