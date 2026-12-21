package com.example.fish_care.zip.service;

import com.example.fish_care.zip.exception.BusinessRuleException;
import com.example.fish_care.zip.exception.ForbiddenActionException;
import com.example.fish_care.zip.exception.NotFoundException;
import com.example.fish_care.zip.model.Aquarist;
import com.example.fish_care.zip.model.Aquarium;
import com.example.fish_care.zip.model.Owner;
import com.example.fish_care.zip.model.Role;
import com.example.fish_care.zip.model.User;
import com.example.fish_care.zip.repository.AquariumRepository;
import com.example.fish_care.zip.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AquariumRepository aquariumRepository;

    private static final int MIN_USERNAME_LENGTH = 4;
    private static final int MIN_PASSWORD_LENGTH = 6;

    public UserService(UserRepository userRepository, AquariumRepository aquariumRepository) {
        this.userRepository = userRepository;
        this.aquariumRepository = aquariumRepository;
    }

    //create
    public User register(String name, String username, String password, Role role) {
        if(name == null || name.isBlank())
            throw new BusinessRuleException("Name is required");

        if(username == null || username.trim().length() < MIN_USERNAME_LENGTH)
            throw new BusinessRuleException("Username must have at least 3 characters");

        if(password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new BusinessRuleException("Password must have at least 4 characters");

        if(role == null)
            throw new BusinessRuleException("Role is required");

        String cleanUsername = username.trim();
        if(userRepository.existsByUsername(cleanUsername))
            throw new BusinessRuleException("Username is already taken");

        User user;
        if(role == Role.OWNER)
            user = new Owner(null, name.trim(), cleanUsername, password);
        else
            user = new Aquarist(null, name.trim(), cleanUsername, password);

        return userRepository.save(user);
    }

    //login
    public User login(String username, String password) {
        if(username == null || password == null)
            throw new ForbiddenActionException("Invalid username or password");

        Optional<User> result = userRepository.findByUsername(username.trim());
        if(result.isEmpty())
            throw new ForbiddenActionException("Invalid username or password");

        User user = result.get();
        if (!user.getPassword().equals(password))
            throw new ForbiddenActionException("Invalid username or password");

        return user;
    }

    //read
    public User getById(int id) {
        Optional<User> result = userRepository.findById(id);
        if(result.isEmpty())
            throw new NotFoundException("User not found: " + id);

        return result.get();
    }

    public List<User> getAllAquarists() {
        return userRepository.findByRole(Role.AQUARIST);
    }

    public List<User> getAquaristsOfAquarium(int ownerId, int aquariumId) {
        Optional<Aquarium> result = aquariumRepository.findById(aquariumId);
        if(result.isEmpty())
            throw new NotFoundException("Aquarium not found: " + aquariumId);

        Aquarium aquarium = result.get();
        if(aquarium.getOwnerId() == null || aquarium.getOwnerId() != ownerId)
            throw new ForbiddenActionException("This aquarium belongs to another owner");

        return userRepository.findAquaristsByAquariumId(aquariumId);
    }
}
