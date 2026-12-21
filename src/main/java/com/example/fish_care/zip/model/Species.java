package com.example.fish_care.zip.model;

public enum Species {
    GOLDFISH   (false,  0.0,   0.5,   5,  25,  20,   300,   3,   1.2,   15,   0.03, 30, 45,  16),
    GUPPY      (false,  0.0,   2.0,   2,  6,   0.2,  1.5,   1,   0.20,  3,    0.05, 14, 21,  12),
    ANGELFISH  (false,  0.0,   0.3,   10, 15,  30,   150,   2,   0.7,   10,   0.03, 7,  14,  12),
    CLOWNFISH  (false,  30.0,  36.0,  6,  11,  10,   25,    1,   1.5,   12,   0.04, 10, 14,  12),
    BLUE_TANG  (false,  32.0,  36.0,  15, 30,  100,  300,   2,   1.7,   20,   0.03, -1, 365, 8);

    private final boolean predator;
    private final double minSalinity;
    private final double maxSalinity;
    private final double minLength, maxLength;
    private final double minWeight, maxWeight;
    private final int pollutionFactor;
    private final double maturityAge;
    private final int maxAge;
    private final double foodPercent;
    private final int minSpawningInterval;
    private final int maxSpawningInterval;
    private final int feedingInterval;    //in hours

    Species(boolean predator, double minSalinity, double maxSalinity,
            double minLength, double maxLength,
            double minWeight, double maxWeight,
            int pollutionFactor, double maturityAge, int maxAge,
            double foodPercent, int minSpawningInterval, int maxSpawningInterval,
            int feedingInterval) {
        this.predator = predator;
        this.minSalinity = minSalinity;
        this.maxSalinity = maxSalinity;
        this.minLength = minLength; this.maxLength = maxLength;
        this.minWeight = minWeight; this.maxWeight = maxWeight;
        this.pollutionFactor = pollutionFactor;
        this.maturityAge = maturityAge;
        this.maxAge = maxAge;
        this.foodPercent = foodPercent;
        this.minSpawningInterval = minSpawningInterval;
        this.maxSpawningInterval = maxSpawningInterval;
        this.feedingInterval = feedingInterval;
    }

    public boolean isPredator() { return predator; }   //---
    public double getMinSalinity() { return minSalinity; }
    public double getMaxSalinity() { return maxSalinity; }
    public double getMinLength() { return minLength; }
    public double getMaxLength() { return maxLength; }
    public double getMinWeight() { return minWeight; }
    public double getMaxWeight() { return maxWeight; }
    public double getMaturityAge() { return maturityAge; }
    public int getMaxAge() { return maxAge; }
    public int getPollutionFactor() { return pollutionFactor; }
    public double getFoodPercent() { return foodPercent; }
    public int getMinSpawningInterval() { return minSpawningInterval; }
    public int getMaxSpawningInterval() { return maxSpawningInterval; }
    public int getFeedingIntervalHours() { return feedingInterval; }

    public boolean isLengthValid(double length) {
        return length >= minLength && length <= maxLength;
    }
    public boolean isWeightValid(double weight) {
        return weight >= minWeight && weight <= maxWeight;
    }
    public boolean isSalinityComfortable(double salinity) {
        return salinity >= minSalinity && salinity <= maxSalinity;
    }
}
