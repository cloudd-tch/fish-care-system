package com.example.fish_care.zip.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class Aquarium implements Comparable<Aquarium> {
    private Integer id;
    private String name;
    private Size size;
    private double salinity;
    private double pollution;    //0-100
    private LocalDateTime lastFedAt;
    private LocalDate lastSpawnCheck;
    private Integer ownerId;
    private List<Fish> fishList = new ArrayList<>();

    private static final int defaultFeedingInterval = 12;
    private static final double cleaningChange = 30;
    private static final double clean_Threshold = 40;
    private static final double needsCleaning_Threshold = 75;

    public Aquarium(Integer id, String name, Size size,
                    double salinity, double pollution,
                    LocalDateTime lastFedAt, LocalDate lastSpawnCheck,
                    Integer ownerId) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.salinity = salinity;
        this.pollution = pollution;
        this.lastFedAt = lastFedAt;
        this.lastSpawnCheck = lastSpawnCheck;
        this.ownerId = ownerId;
    }

    public Aquarium() {}

    public Integer getId() { return id; }
    public String getName() { return name; }
    public Size getSize() { return size; }
    public double getSalinity() { return salinity; }
    public double getPollution() { return pollution; }
    public LocalDateTime getLastFedAt() { return lastFedAt; }
    public LocalDate getLastSpawnCheck() { return lastSpawnCheck; }
    public Integer getOwnerId() { return ownerId; }

    public List<Fish> getFishList() { return Collections.unmodifiableList(fishList); }


    public void setId(Integer id) { this.id = id; }
    public void setName(String name) {
        if(name == null)
            throw new IllegalArgumentException("name cannot be null");
        this.name = name;
    }
    public void setSize(Size size) {
        if(size == null)
            throw new IllegalArgumentException("size cannot be null");
        this.size = size;
    }
    public void setSalinity(double salinity) {
        if(salinity < 0)                                   // 0 = fresh water
            throw new IllegalArgumentException("salinity cannot be < 0");
        this.salinity = salinity;
    }
    public void setPollution(double pollution) {
        if(pollution < 0 || pollution > 100)
            throw new IllegalArgumentException("pollution cannot be > 100 or < 0");
        this.pollution = pollution;
    }
    public void setLastFedAt(LocalDateTime lastFedAt) { this.lastFedAt = lastFedAt;}
    public void setLastSpawnCheck(LocalDate lastSpawnCheck) { this.lastSpawnCheck = lastSpawnCheck; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }
    //* * *
    public void setFishList(List<Fish> fishes) { this.fishList = new ArrayList<>(fishes); }

    public void addFish(Fish fish) {
        if(fish == null) throw new IllegalArgumentException("fish is null");
        if(fishList.contains(fish)) throw new IllegalArgumentException("Fish already id in this aquarium");
        if (!canAddFish()) throw new IllegalStateException("Aquarium is full");
        if (!isCompatible(fish)) throw new IllegalArgumentException("Fish is not compatible with this aquarium");
        fishList.add(fish);
    }
    public void removeFish(Fish fish) {
        fishList.remove(fish);
    }


    public boolean canAddFish() {
        if(size == null)
            return false;
        return fishList.size() < size.getMaxFishNum();
    }

    public int getFeedingIntervalHours() {
        return fishList.stream()
                .mapToInt(f -> f.getSpecies().getFeedingIntervalHours())
                .min()
                .orElse(defaultFeedingInterval);
    }

    public boolean isHungry(LocalDateTime now) {
        if(fishList.isEmpty()) return false;
        if(lastFedAt == null) return true;
        return Duration.between(lastFedAt, now).toHours() >= getFeedingIntervalHours();
    }

    public double calculateDailyFood() {
        return fishList.stream().
                mapToDouble(Fish::calculateDailyFood).sum();
    }

    public void feed(LocalDateTime now) {
        if(fishList.isEmpty()) throw new IllegalArgumentException("No fish to feed");
        this.lastFedAt = now;
        this.pollution = Math.min(100, pollution + getFeedingPollution());
    }

    private double getFeedingPollution() {
        return fishList.stream()
                .mapToDouble(f -> f.getSpecies().getPollutionFactor())
                .sum();
    }

    public CleanlinessStatus getCleanlinessStatus() {
        if(pollution < clean_Threshold) return CleanlinessStatus.CLEAN;
        if(pollution < needsCleaning_Threshold) return CleanlinessStatus.NEEDS_CLEANING;
        return CleanlinessStatus.CRITICAL;
    }

    public void clean() {
        pollution = Math.max(0, pollution - cleaningChange);
    }

    public void changeWater(double newSalinity) {
        boolean allFit = fishList.stream().allMatch(f -> f.getSpecies().isSalinityComfortable(newSalinity));
        if(!allFit) throw new IllegalArgumentException("New salinity is unsuitable for some fish");
        pollution = 0;
        salinity = newSalinity;
    }

    public boolean hasPredators() {
        return fishList.stream()
                .anyMatch(f -> f.getSpecies().isPredator());
    }

    public boolean isSalinityFits(Fish fish) {
        return fish.getSpecies().isSalinityComfortable(salinity);
    }

    public boolean isCompatible(Fish fish) {
        if (!isSalinityFits(fish)) return false;
        if (fishList.isEmpty()) return true;
        return fish.getSpecies().isPredator() == hasPredators();
    }

    @Override
    public boolean equals(Object o) {
        if(this == o)
            return true;
        if(o == null || getClass() != o.getClass())
            return false;
        Aquarium other = (Aquarium) o;
        return id != null && id.equals(other.id);
    }
    @Override
    public int hashCode() { return Objects.hashCode(id); }
    @Override
    public int compareTo(Aquarium otherAquarium) {
        if(otherAquarium == null)
            return 1;
        return Comparator.nullsFirst(Integer::compareTo)
                .compare(this.id, otherAquarium.id);
    }
    @Override
    public String toString() {
        return "Aquarium{id=" + id + ", name='" + name + "', size=" + size +
                ", salinity=" + salinity + ", pollution=" + pollution +
                ", fish=" + fishList.size() + "}";
    }

    public Set<Species> getBreedingSpecies() {
        return fishList.stream()
                .filter(Fish::isMature)
                .filter(f -> f.getSpecies().getMinSpawningInterval() > 0)   // species with -1 do not spawn here
                .collect(Collectors.groupingBy(Fish::getSpecies))
                .entrySet().stream()
                .filter(e -> e.getValue().stream().anyMatch(f -> f.getSex() == Sex.MALE)
                        && e.getValue().stream().anyMatch(f -> f.getSex() == Sex.FEMALE))
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
    public boolean hasBreedingPair() {
        return !getBreedingSpecies().isEmpty();
    }
    public SpawnStatus getSpawnStatus(LocalDate today) {
        Optional<Species> earliest = getBreedingSpecies().stream()
                .min(Comparator.comparingInt(Species::getMinSpawningInterval));
        if (earliest.isEmpty()) return SpawnStatus.NONE;
        if (lastSpawnCheck == null) return SpawnStatus.OVERDUE;

        long days = ChronoUnit.DAYS.between(lastSpawnCheck, today);
        Species s = earliest.get();
        if (days < s.getMinSpawningInterval()) return SpawnStatus.NONE;
        if (days <= s.getMaxSpawningInterval()) return SpawnStatus.WINDOW;
        return SpawnStatus.OVERDUE;
    }
    public void markSpawnChecked(LocalDate today) {
        this.lastSpawnCheck = today;
    }
}
