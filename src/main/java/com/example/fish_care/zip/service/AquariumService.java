package com.example.fish_care.zip.service;

import com.example.fish_care.zip.exception.BusinessRuleException;
import com.example.fish_care.zip.exception.ForbiddenActionException;
import com.example.fish_care.zip.exception.NotFoundException;
import com.example.fish_care.zip.model.Aquarium;
import com.example.fish_care.zip.model.CleanlinessStatus;
import com.example.fish_care.zip.model.Fish;
import com.example.fish_care.zip.model.Role;
import com.example.fish_care.zip.model.Size;
import com.example.fish_care.zip.model.SpawnStatus;
import com.example.fish_care.zip.model.Species;
import com.example.fish_care.zip.model.User;
import com.example.fish_care.zip.repository.AquariumRepository;
import com.example.fish_care.zip.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class AquariumService {

    private final AquariumRepository aquariumRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AquariumService(AquariumRepository aquariumRepository,
                           UserRepository userRepository,
                           NotificationService notificationService) {
        this.aquariumRepository = aquariumRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    //create (owner)
    public Aquarium createAquarium(int ownerId, String name, Size size, double salinity) {
        User owner = findUser(ownerId);
        if(owner.getRole() != Role.OWNER)
            throw new ForbiddenActionException("Only owners can create aquariums");

        if(name == null || name.isBlank())
            throw new BusinessRuleException("Name is required");

        if(size == null)
            throw new BusinessRuleException("Size is required");

        if(salinity < 0)
            throw new BusinessRuleException("Salinity can't be negative");

        Aquarium aquarium = new Aquarium();
        aquarium.setName(name.trim());
        aquarium.setSize(size);
        aquarium.setSalinity(salinity);
        aquarium.setPollution(0);
        aquarium.setOwnerId(ownerId);
        return aquariumRepository.save(aquarium);
    }

    //delete (owner)
    public void deleteAquarium(int ownerId, int aquariumId) {
        Aquarium aquarium = findAquarium(aquariumId);
        if(aquarium.getOwnerId() == null || aquarium.getOwnerId() != ownerId)
            throw new ForbiddenActionException("This aquarium belongs to another owner");
        aquariumRepository.deleteById(aquariumId);
    }

    //assign aquarist (owner)
    public void assignAquarist(int ownerId, int aquariumId, int aquaristId) {
        Aquarium aquarium = findAquarium(aquariumId);
        if(aquarium.getOwnerId() == null || aquarium.getOwnerId() != ownerId)
            throw new ForbiddenActionException("This aquarium belongs to another owner");
        User aquarist = findUser(aquaristId);
        if(aquarist.getRole() != Role.AQUARIST)
            throw new BusinessRuleException("This user is not an aquarist");
        if(aquariumRepository.isAquaristAssigned(aquariumId, aquaristId))
            throw new BusinessRuleException("Aquarist is already assigned to this aquarium");
        aquariumRepository.assignAquarist(aquariumId, aquaristId);
    }

    //unassign aquarist (owner)
    public void unassignAquarist(int ownerId, int aquariumId, int aquaristId) {
        Aquarium aquarium = findAquarium(aquariumId);
        if(aquarium.getOwnerId() == null || aquarium.getOwnerId() != ownerId)
            throw new ForbiddenActionException("This aquarium belongs to another owner");
        if(!aquariumRepository.unassignAquarist(aquariumId, aquaristId))
            throw new BusinessRuleException("This aquarist is not assigned to the aquarium");
    }

    //read
    public List<Aquarium> getAquariumsFor(int userId) {
        User user = findUser(userId);
        List<Aquarium> list = new ArrayList<>(user.getRole() == Role.OWNER
                ? aquariumRepository.findByOwnerId(userId)
                : aquariumRepository.findByAquaristId(userId));
        Collections.sort(list);          // uses Aquarium.compareTo
        return list;
    }

    public Aquarium getAquariumFor(int userId, int aquariumId) {
        User user = findUser(userId);
        Aquarium aquarium = findAquarium(aquariumId);
        checkAccess(user, aquarium);
        return aquarium;
    }

    //feed (aquarist)
    public Aquarium feed(int aquaristId, int aquariumId) {
        User aquarist = findAquarist(aquaristId);
        Aquarium aquarium = findAquarium(aquariumId);
        checkAssigned(aquarist, aquarium);

        if(aquarium.getFishList().isEmpty())
            throw new BusinessRuleException("There are no fish to feed");
        if(!aquarium.isHungry(LocalDateTime.now()))
            throw new BusinessRuleException("Fish are not hungry yet, feed every "
                    + aquarium.getFeedingIntervalHours() + " h");
        aquarium.feed(LocalDateTime.now());

        saveAndNotify(aquarium, aquarist.getName() + " fed aquarium \"" + aquarium.getName()
                + "\" (pollution: " + (int) aquarium.getPollution() + "%, daily food norm: "
                + String.format("%.1f", aquarium.calculateDailyFood()) + " g)");

        if(aquarium.getCleanlinessStatus() == CleanlinessStatus.CRITICAL) {
            notificationService.notifyOwner(aquarium.getOwnerId(),
                    "Aquarium \"" + aquarium.getName() + "\" is critically polluted and needs cleaning");
        }
        return aquarium;
    }

    //clean (aquarist)
    public Aquarium clean(int aquaristId, int aquariumId) {
        User aquarist = findAquarist(aquaristId);
        Aquarium aquarium = findAquarium(aquariumId);
        checkAssigned(aquarist, aquarium);

        aquarium.clean();

        saveAndNotify(aquarium, aquarist.getName() + " cleaned aquarium \"" + aquarium.getName()
                + "\" (pollution: " + (int) aquarium.getPollution() + "%)");
        return aquarium;
    }

    //change water (aquarist)
    public Aquarium changeWater(int aquaristId, int aquariumId, double newSalinity) {
        User aquarist = findAquarist(aquaristId);
        Aquarium aquarium = findAquarium(aquariumId);
        checkAssigned(aquarist, aquarium);

        if(newSalinity < 0)
            throw new BusinessRuleException("Salinity can't be negative");
        for(Fish fish : aquarium.getFishList()) {
            Species sp = fish.getSpecies();
            if(!sp.isSalinityComfortable(newSalinity))
                throw new BusinessRuleException(sp + " needs salinity " + sp.getMinSalinity()
                        + " - " + sp.getMaxSalinity() + ", but you entered " + newSalinity);
        }
        aquarium.changeWater(newSalinity);

        saveAndNotify(aquarium, aquarist.getName() + " changed the water in \"" + aquarium.getName()
                + "\" (salinity: " + newSalinity + ")");
        return aquarium;
    }

    //check for eggs/fry (aquarist)
    public Aquarium markSpawnChecked(int aquaristId, int aquariumId) {
        User aquarist = findAquarist(aquaristId);
        Aquarium aquarium = findAquarium(aquariumId);
        checkAssigned(aquarist, aquarium);

        if(!aquarium.hasBreedingPair())
            throw new BusinessRuleException("There is no breeding pair in this aquarium, nothing to check");
        aquarium.markSpawnChecked(LocalDate.now());

        saveAndNotify(aquarium, aquarist.getName() + " checked aquarium \"" + aquarium.getName()
                + "\" for eggs and fry");
        return aquarium;
    }

    //automatic reminders for owners (for a quick demo use fixedRate = 10_000)
    @Scheduled(fixedRate = 300_000)
    public void checkAllAquariums() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = LocalDate.now();
        for(Aquarium a : aquariumRepository.findAll()) {
            if(a.isHungry(now))
                notificationService.notifyOwnerOnce(a.getOwnerId(),
                        "Aquarium \"" + a.getName() + "\": fish are hungry (feed every "
                                + a.getFeedingIntervalHours() + " h)");

            SpawnStatus status = a.getSpawnStatus(today);
            if(status == SpawnStatus.WINDOW)
                notificationService.notifyOwnerOnce(a.getOwnerId(),
                        "Aquarium \"" + a.getName() + "\": spawning window is open, check for eggs and fry");
            else if(status == SpawnStatus.OVERDUE)
                notificationService.notifyOwnerOnce(a.getOwnerId(),
                        "Aquarium \"" + a.getName() + "\": eggs/fry check is overdue");
        }
    }

    //helpers
    private User findUser(int id) {
        Optional<User> result = userRepository.findById(id);
        if(result.isEmpty())
            throw new NotFoundException("User not found: " + id);
        return result.get();
    }
    private User findAquarist(int id) {
        User user = findUser(id);
        if(user.getRole() != Role.AQUARIST)
            throw new ForbiddenActionException("Only aquarists can do this");
        return user;
    }
    private Aquarium findAquarium(int id) {
        Optional<Aquarium> result = aquariumRepository.findById(id);
        if(result.isEmpty())
            throw new NotFoundException("Aquarium not found: " + id);
        return result.get();
    }

    // owner of the aquarium or aquarist assigned to it
    private void checkAccess(User user, Aquarium aquarium) {
        boolean allowed;
        if(user.getRole() == Role.OWNER)
            allowed = aquarium.getOwnerId() != null && aquarium.getOwnerId().equals(user.getId());
        else
            allowed = aquariumRepository.isAquaristAssigned(aquarium.getId(), user.getId());

        if(!allowed)
            throw new ForbiddenActionException("You have no access to this aquarium");
    }

    private void checkAssigned(User aquarist, Aquarium aquarium) {
        if(!aquariumRepository.isAquaristAssigned(aquarium.getId(), aquarist.getId()))
            throw new ForbiddenActionException("You are not assigned to this aquarium");
    }

    //save
    private void saveAndNotify(Aquarium aquarium, String message) {
        aquariumRepository.save(aquarium);
        notificationService.notifyOwner(aquarium.getOwnerId(), message);
    }
}
