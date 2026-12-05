package com.example.mallmanagementsystem.repository;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class InFileRepository<T> implements BaseRepository<T> {
    private final File file;
    private final ObjectMapper objectMapper;
    private final Function<T, String> idExtractor;
    private final JavaType listType;

    public InFileRepository(Class<T> entityClass, Function<T, String> idExtractor, String filePath) {
        this.file = new File(filePath);
        this.objectMapper = new ObjectMapper();
        this.idExtractor = idExtractor;
        this.listType = objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass);
    }

    @Override
    public T save(T entity) {
        List<T> entities = findAll();
        String id = idExtractor.apply(entity);

        int existingIndex = -1;
        if (id != null) {
            for (int i = 0; i < entities.size(); i++) {
                if (Objects.equals(idExtractor.apply(entities.get(i)), id)) {
                    existingIndex = i;
                    break;
                }
            }
        }

        if (existingIndex >= 0) {
            entities.set(existingIndex, entity);
        } else {
            entities.add(entity);
        }

        writeToFile(entities);
        return entity;
    }

    @Override
    public T update(T entity) {
        List<T> entities = findAll();
        String id = idExtractor.apply(entity);

        int index = -1;
        for (int i = 0; i < entities.size(); i++) {
            if (id != null && Objects.equals(idExtractor.apply(entities.get(i)), id)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            throw new RuntimeException("Cannot update: Entity with ID " + id + " not found.");
        }

        entities.set(index, entity);
        writeToFile(entities);
        return entity;
    }

    @Override
    public List<T> findAll() {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(file, listType);
        } catch (IOException e) {
            throw new RuntimeException("Could not read from file", e);
        }
    }

    @Override
    public T findById(String id) {
        if (id == null) return null;
        return findAll().stream()
                .filter(entity -> Objects.equals(idExtractor.apply(entity), id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void delete(String id) {
        List<T> entities = findAll();
        entities.removeIf(item -> Objects.equals(idExtractor.apply(item), id));
        writeToFile(entities);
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
        for (T entity : findAll()) {
            ids.add(idExtractor.apply(entity));
        }
        return ids;
    }

    private void writeToFile(List<T> entities) {
        try {
            objectMapper.writerFor(listType)
                    .withDefaultPrettyPrinter()
                    .writeValue(file, entities);
        } catch (IOException e) {
            throw new RuntimeException("Could not save to file", e);
        }
    }
}