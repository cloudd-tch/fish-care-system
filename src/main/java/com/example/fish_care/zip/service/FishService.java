package com.example.fish_care.zip.service;

import com.example.fish_care.zip.exception.BusinessRuleException;
import com.example.fish_care.zip.exception.NotFoundException;
import com.example.fish_care.zip.model.Aquarium;
import com.example.fish_care.zip.model.Fish;
import com.example.fish_care.zip.model.Species;
import com.example.fish_care.zip.repository.FishRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FishService {

    private final FishRepository fishRepository;
    private final AquariumService aquariumService;

    public FishService(FishRepository fishRepository, AquariumService aquariumService) {
        this.fishRepository = fishRepository;
        this.aquariumService = aquariumService;
    }

    //create (owner of the aquarium or assigned aquarist)
    public Fish addFish(int userId, int aquariumId, Fish fish) {
        Aquarium aquarium = aquariumService.getAquariumFor(userId, aquariumId);

        if(fish.getSex() == null)
            throw new BusinessRuleException("Sex is required");

        checkFishData(fish.getName(), fish.getSpecies(), fish.getAge(), fish.getLength(), fish.getWeight());

        if(fish.isTooOld())
            throw new BusinessRuleException("Age is above the maximum for " + fish.getSpecies()
                    + " (" + fish.getSpecies().getMaxAge() + ")");

        if(!aquarium.canAddFish())
            throw new BusinessRuleException("Aquarium is full (max " + aquarium.getSize().getMaxFishNum() + " fish)");

        if(!aquarium.isSalinityFits(fish))
            throw new BusinessRuleException(fish.getSpecies() + " needs salinity "
                    + fish.getSpecies().getMinSalinity() + " - " + fish.getSpecies().getMaxSalinity()
                    + ", but the aquarium has " + aquarium.getSalinity());

        if(!aquarium.isCompatible(fish))
            throw new BusinessRuleException("Predators and peaceful fish cannot share an aquarium");

        fish.setId(null);
        fish.setAquariumId(aquariumId);
        return fishRepository.save(fish);
    }

    //read
    public Fish getFish(int userId, int fishId) {
        Optional<Fish> result = fishRepository.findById(fishId);
        if(result.isEmpty())
            throw new NotFoundException("Fish not found: " + fishId);

        Fish fish = result.get();
        aquariumService.getAquariumFor(userId, fish.getAquariumId());
        return fish;
    }

    //update
    public Fish updateFish(int userId, int fishId, String name, String color,
                           double age, double length, double weight) {
        Fish fish = getFish(userId, fishId);
        checkFishData(name, fish.getSpecies(), age, length, weight);

        fish.setName(name.trim());
        fish.setColor(color);
        fish.setAge(age);
        fish.setLength(length);
        fish.setWeight(weight);
        return fishRepository.save(fish);
    }

    //delete
    public void removeFish(int userId, int fishId) {
        Fish fish = getFish(userId, fishId);
        fishRepository.deleteById(fish.getId());
    }

    //the rules for fish data
    private void checkFishData(String name, Species species, double age, double length, double weight) {
        if(name == null || name.isBlank())
            throw new BusinessRuleException("Name is required");

        if(species == null)
            throw new BusinessRuleException("Species is required");

        if(age < 0)
            throw new BusinessRuleException("Age can't be negative");

        if(!species.isLengthValid(length))
            throw new BusinessRuleException("Length for " + species + " must be between "
                    + species.getMinLength() + " and " + species.getMaxLength() + " cm");

        if(!species.isWeightValid(weight))
            throw new BusinessRuleException("Weight for " + species + " must be between "
                    + species.getMinWeight() + " and " + species.getMaxWeight() + " g");
    }
}
