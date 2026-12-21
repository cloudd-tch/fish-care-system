package com.example.fish_care.zip.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Owner extends User {
    private List<Aquarium> aquariums = new ArrayList<>();

    public Owner(Integer id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override
    public Role getRole() { return Role.OWNER; }

    public void addAquarium(Aquarium a) {
        if(a==null)
            throw new IllegalArgumentException("Aquarium is null");
        if(aquariums.contains(a)) return;
        a.setOwnerId(getId());
        aquariums.add(a);
    }
    // * * *
    public List<Aquarium> getAquariums() {
        return Collections.unmodifiableList(aquariums);
    }
}
