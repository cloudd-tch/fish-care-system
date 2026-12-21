package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Aquarist;
import com.example.fish_care.zip.model.Owner;
import com.example.fish_care.zip.model.Role;
import com.example.fish_care.zip.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcUserRepository implements UserRepository {

    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String username = rs.getString("username");
        String password = rs.getString("password");
        Role role = Role.valueOf(rs.getString("role"));

        return switch (role) {
            case OWNER -> new Owner(id, name, username, password);
            case AQUARIST -> new Aquarist(id, name, username, password);
        };
    };

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("users")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.query("SELECT * FROM users ORDER BY id", USER_MAPPER);
    }

    @Override
    public Optional<User> findById(int id) {
        return jdbcTemplate.query("SELECT * FROM users WHERE id = ?", USER_MAPPER, id)
                .stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbcTemplate.query("SELECT * FROM users WHERE username = ?", USER_MAPPER, username)
                .stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    @Override
    public List<User> findByRole(Role role) {
        return jdbcTemplate.query(
                "SELECT * FROM users WHERE role = ? ORDER BY id", USER_MAPPER, role.name());
    }

    @Override
    public List<User> findAquaristsByAquariumId(int aquariumId) {
        String sql = "SELECT u.* FROM users u " +
                "JOIN aquarium_aquarist aa ON aa.aquarist_id = u.id " +
                "WHERE aa.aquarium_id = ? ORDER BY u.id";
        return jdbcTemplate.query(sql, USER_MAPPER, aquariumId);
    }

    @Override
    public User save(User user) {
        if(user.getId() == null) {
            Map<String, Object> params = new HashMap<>();
            params.put("name", user.getName());
            params.put("username", user.getUsername());
            params.put("password", user.getPassword());
            params.put("role", user.getRole().name());

            Number key = insert.executeAndReturnKey(params);
            user.setId(key.intValue());
        } else {
            int rows = jdbcTemplate.update(
                    "UPDATE users SET name = ?, username = ?, password = ?, role = ? WHERE id = ?",
                    user.getName(), user.getUsername(), user.getPassword(),
                    user.getRole().name(), user.getId());
            if(rows == 0)
                throw new EmptyResultDataAccessException("User not found: id=" + user.getId(), 1);
        }
        return user;
    }

    @Override
    public boolean deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM users WHERE id = ?", id) > 0;
    }
}
