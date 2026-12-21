package com.example.fish_care.zip.model;

import java.util.HashSet;
import java.util.Set;

public class Aquarist extends User {
    private Set<Aquarium> assignedAquariums =  new HashSet<>();

    public Aquarist(Integer id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override
    public Role getRole() {
        return Role.AQUARIST;
    }
    public void assign(Aquarium a) {
        if(a==null)
            throw new IllegalArgumentException("Aquarium is null");
        assignedAquariums.add(a);
    }
    public void unassign(Aquarium a) {
        assignedAquariums.remove(a);
    }
    //* * *
    public boolean canServe(Aquarium a) {
        return assignedAquariums.contains(a);
    }
}
