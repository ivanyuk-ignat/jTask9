package ru.university.ivanyuk.repository;

import ru.university.ivanyuk.model.Intersection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class IntersectionRepositoryInMemoryImpl implements IntersectionRepository {
    private final Map<UUID, Intersection> storage;

    public IntersectionRepositoryInMemoryImpl() {
        this.storage = new HashMap<>();
    }

    public IntersectionRepositoryInMemoryImpl(Map<UUID, Intersection> storage) {
        this.storage = storage;
    }

    public List<Intersection> getAll() {
        return new ArrayList<>(storage.values());
    }

    public Optional<Intersection> getById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    public Intersection create(Intersection intersection) {
        storage.put(intersection.getId(), intersection);
        return intersection;
    }

    public Intersection update(Intersection intersection) {
        if (!storage.containsKey(intersection.getId())) {
            return null;
        }
        storage.put(intersection.getId(), intersection);
        return intersection;
    }

    public boolean delete(UUID id) {
        return storage.remove(id) != null;
    }
}