package com.example.fish_care.zip.repository;
import com.example.fish_care.zip.model.Aquarium;

import java.util.List;
import java.util.Optional;

public interface AquariumRepository {
    List<Aquarium> findAll();

    Optional<Aquarium> findById(int id);

    List<Aquarium> findByOwnerId(int ownerId);

    List<Aquarium> findByAquaristId(int aquaristId);

    Aquarium save(Aquarium aquarium);

    boolean deleteById(int id);

    // relation aquarium <-> aquarist (N:M)

    void assignAquarist(int aquariumId, int aquaristId);

    boolean unassignAquarist(int aquariumId, int aquaristId);

    boolean isAquaristAssigned(int aquariumId, int aquaristId);
}
