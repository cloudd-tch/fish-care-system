package com.example.fish_care.zip.model;
import java.util.Objects;

public abstract class User {
    private Integer id;
    private String name;
    private String username;
    private String password;

    public User() {}

    public User(Integer id, String name, String username, String password) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public abstract Role getRole();

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setId(Integer id) { this.id = id; }
    public void setName(String name) {
        if(name == null)
            throw new IllegalArgumentException("name cannot be null");
        this.name = name;
    }
    public void setUsername(String username) {
        if(username == null)
            throw new IllegalArgumentException("username cannot be null");
        this.username = username;
    }
    public void setPassword(String password) {
        if(password  == null)
            throw new IllegalArgumentException("password cannot be null");
        this.password  = password;
    }

    @Override
    public boolean equals(Object o) {
        if(this == o)
            return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id != null && id.equals(user.id);
    }
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', username='" + username + "'}";
    }
}
