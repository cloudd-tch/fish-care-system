package com.example.fish_care.zip.model;

import java.util.Objects;

public class Fish {
    private Integer id;
    private String name;
    private Species species;
    private Sex sex;
    private double age;
    private double length;           //in cm
    private double weight;          //in gr
    private String color;
    private Integer aquariumId;

    public Fish() {}

    public Fish(Integer id, String name, Species species, Sex sex, double age, double length, double weight, String color, Integer aquariumId) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.sex = sex;
        this.age = age;
        this.length = length;
        this.weight = weight;
        this.color = color;
        this.aquariumId = aquariumId;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public Species getSpecies() { return species; }
    public Sex getSex() { return sex; }
    public double getAge() { return age; }
    public double getLength() { return length; }
    public double getWeight() { return weight; }
    public String getColor() { return color; }
    public Integer getAquariumId() { return aquariumId; }

    public void setId(Integer id) { this.id = id; }
    public void setName(String name) {
        if(name == null)
            throw new IllegalArgumentException("name cannot be null");
        this.name = name;
    }
    public void setSpecies(Species species) { this.species = species; }
    public void setSex(Sex sex) {
        if(sex == null)
            throw new IllegalArgumentException("sex cannot be null");
        this.sex = sex;
    }
    public void setAge(double age) {
        if(age < 0)
            throw new IllegalArgumentException("age cannot be negative");
        this.age = age;
    }
    public void setLength(double length) {
        if(length < 0)
            throw new IllegalArgumentException("length cannot be negative");
        this.length = length;
    }
    public void setWeight(double weight) {
        if(weight < 0)
            throw new IllegalArgumentException("weight cannot be negative");
        this.weight = weight;
    }
    public void setColor(String color) { this.color = color; }
    public void setAquariumId(Integer aquariumId) { this.aquariumId = aquariumId; }

    public double calculateDailyFood() {
        return weight * species.getFoodPercent();
    }
    public boolean isMature() {
        return age >= species.getMaturityAge();
    }
    public boolean isTooOld() {
        return age > species.getMaxAge();
    }

    @Override
    public boolean equals(Object o) {
        if(this == o)
            return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fish other = (Fish) o;
        return id != null && id.equals(other.id);
    }
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    @Override
    public String toString() {
        return "Fish{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", species=" + species +
                ", sex=" + sex +
                ", age=" + age +
                ", length=" + length +
                ", weight=" + weight +
                ", color='" + color + '\'' +
                ", aquariumId=" + aquariumId +
                '}';
    }
}

