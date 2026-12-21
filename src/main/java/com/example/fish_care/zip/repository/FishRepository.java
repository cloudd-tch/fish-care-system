package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Fish;

import java.util.List;
import java.util.Optional;

public interface FishRepository {
    List<Fish> findAll();
    Optional<Fish> findById(int id);
    List<Fish> findByAquariumId(int aquariumId);

    Fish save(Fish fish);

    boolean deleteById(int id);
}
