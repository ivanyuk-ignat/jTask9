package ru.university.ivanyuk.repository;

import ru.university.ivanyuk.model.Intersection;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IntersectionRepository {
    List<Intersection> getAll();
    Optional<Intersection> getById(UUID id);
    Intersection create(Intersection intersection);
    Intersection update(Intersection intersection);
    boolean delete(UUID id);
}