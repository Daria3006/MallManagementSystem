package com.example.mallmanagementsystem.repository;

import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Transactional
public class InDatabaseRepository<T> implements BaseRepository<T> {
    private final Class<T> entityClass;
    private final Function<T, String> idExtractor;
    private final EntityManager entityManager;

    public InDatabaseRepository(Class<T> entityClass, Function<T, String> idExtractor, EntityManager entityManager) {
        this.entityClass = entityClass;
        this.idExtractor = idExtractor;
        this.entityManager = entityManager;
    }

    @Override
    public T save(T entity) {
        return entityManager.merge(entity);
    }

    @Override
    public T update(T entity) {
        String id = idExtractor.apply(entity);
        if (id == null || findById(id) == null) {
            throw new RuntimeException("Cannot update: Entity with ID " + id + " not found.");
        }
        return entityManager.merge(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<T> findAll() {
        return entityManager.createQuery("SELECT e FROM " + entityClass.getSimpleName() + " e", entityClass)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public T findById(String id) {
        if (id == null) return null;
        return entityManager.find(entityClass, id);
    }

    @Override
    public void delete(String id) {
        T entity = findById(id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getNewId() {
        int newId = 1;
        List<String> ids = getAllIds();
        while (ids.contains(String.valueOf(newId))) {
            newId++;
        }
        return String.valueOf(newId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllIds() {
        List<String> ids = new ArrayList<>();
        for (T entity : findAll()) {
            ids.add(idExtractor.apply(entity));
        }
        return ids;
    }
}