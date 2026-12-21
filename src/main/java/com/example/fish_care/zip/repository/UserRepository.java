package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Role;
import com.example.fish_care.zip.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    List<User> findAll();

    Optional<User> findById(int id);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByRole(Role role);

    List<User> findAquaristsByAquariumId(int aquariumId);

    User save(User user);

    boolean deleteById(int id);
}
