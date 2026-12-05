package com.example.mallmanagementsystem.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class InMemoryRepository<T> implements BaseRepository<T> {
    private final List<T> storage = new ArrayList<>();
    private final Function<T, String> idExtractor;

    public InMemoryRepository(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public T save(T entity) {
        String id = idExtractor.apply(entity);
        storage.removeIf(item -> Objects.equals(idExtractor.apply(item), id));
        storage.add(entity);
        return entity;
    }

    @Override
    public T update(T entity) {
        String id = idExtractor.apply(entity);
        for (int i = 0; i < storage.size(); i++) {
            if (id != null && Objects.equals(idExtractor.apply(storage.get(i)), id)) {
                storage.set(i, entity);
                return entity;
            }
        }
        throw new RuntimeException("Cannot update: Entity with ID " + id + " not found.");
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage);
    }

    @Override
    public T findById(String id) {
        if (id == null) return null;
        for (T entity : storage) {
            if (Objects.equals(idExtractor.apply(entity), id)) {
                return entity;
            }
        }
        return null;
    }

    @Override
    public void delete(String id) {
        storage.removeIf(item -> Objects.equals(idExtractor.apply(item), id));
    }

    @Override
    public String getNewId() {
        int newId = 1;
        List<String> ids = getAllIds();
        while (ids.contains(String.valueOf(newId))) {
            newId++;
        }
        return String.valueOf(newId);
    }

    @Override
    public List<String> getAllIds() {
        List<String> ids = new ArrayList<>();
        for (T entity : storage) {
            ids.add(idExtractor.apply(entity));
        }
        return ids;
    }
}