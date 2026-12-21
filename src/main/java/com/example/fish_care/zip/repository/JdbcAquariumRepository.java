package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Aquarium;
import com.example.fish_care.zip.model.Fish;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcAquariumRepository implements AquariumRepository {

    private static final RowMapper<Aquarium> AQUARIUM_MAPPER = new BeanPropertyRowMapper<>(Aquarium.class);
    private static final RowMapper<Fish> FISH_MAPPER = new BeanPropertyRowMapper<>(Fish.class);

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcAquariumRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("aquarium")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Aquarium> findAll() {
        List<Aquarium> list = jdbcTemplate.query(
                "SELECT * FROM aquarium ORDER BY id", AQUARIUM_MAPPER);
        list.forEach(this::loadFish);
        return list;
    }

    @Override
    public Optional<Aquarium> findById(int id) {
        List<Aquarium> list = jdbcTemplate.query(
                "SELECT * FROM aquarium WHERE id = ?", AQUARIUM_MAPPER, id);
        list.forEach(this::loadFish);
        return list.stream().findFirst();
    }

    @Override
    public List<Aquarium> findByOwnerId(int ownerId) {
        List<Aquarium> list = jdbcTemplate.query(
                "SELECT * FROM aquarium WHERE owner_id = ? ORDER BY id", AQUARIUM_MAPPER, ownerId);
        list.forEach(this::loadFish);
        return list;
    }

    @Override
    public List<Aquarium> findByAquaristId(int aquaristId) {
        String sql = "SELECT a.* FROM aquarium a " +
                "JOIN aquarium_aquarist aa ON aa.aquarium_id = a.id " +
                "WHERE aa.aquarist_id = ? ORDER BY a.id";
        List<Aquarium> list = jdbcTemplate.query(sql, AQUARIUM_MAPPER, aquaristId);
        list.forEach(this::loadFish);
        return list;
    }

    private void loadFish(Aquarium aquarium) {
        List<Fish> fishes = jdbcTemplate.query(
                "SELECT * FROM fish WHERE aquarium_id = ? ORDER BY id", FISH_MAPPER, aquarium.getId());
        aquarium.setFishList(fishes);
    }


    @Override
    public Aquarium save(Aquarium aquarium) {
        if(aquarium.getId() == null)
            insertAquarium(aquarium);
        else
            updateAquarium(aquarium);
        return aquarium;
    }

    @Override
    public boolean deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM aquarium WHERE id = ?", id) > 0;
    }

    private void insertAquarium(Aquarium aquarium) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", aquarium.getName());
        params.put("size", aquarium.getSize().name());
        params.put("salinity", aquarium.getSalinity());
        params.put("pollution", aquarium.getPollution());
        params.put("last_fed_at", toTimestamp(aquarium.getLastFedAt()));
        params.put("last_spawn_check", toSqlDate(aquarium.getLastSpawnCheck()));
        params.put("owner_id", aquarium.getOwnerId());

        Number key = insert.executeAndReturnKey(params);
        aquarium.setId(key.intValue());
    }

    private void updateAquarium(Aquarium aquarium) {
        String sql = "UPDATE aquarium SET name = ?, size = ?, salinity = ?, pollution = ?, " +
                "last_fed_at = ?, last_spawn_check = ?, owner_id = ? WHERE id = ?";
        int rows = jdbcTemplate.update(sql,
                aquarium.getName(),
                aquarium.getSize().name(),
                aquarium.getSalinity(),
                aquarium.getPollution(),
                toTimestamp(aquarium.getLastFedAt()),
                toSqlDate(aquarium.getLastSpawnCheck()),
                aquarium.getOwnerId(),
                aquarium.getId());
        if (rows == 0) {
            throw new EmptyResultDataAccessException("Aquarium not found: id=" + aquarium.getId(), 1);
        }
    }

    // aquarists (N:M)

    @Override
    public void assignAquarist(int aquariumId, int aquaristId) {
        if(isAquaristAssigned(aquariumId, aquaristId))
            return;
        jdbcTemplate.update(
                "INSERT INTO aquarium_aquarist (aquarium_id, aquarist_id) VALUES (?, ?)",
                aquariumId, aquaristId);
    }

    @Override
    public boolean unassignAquarist(int aquariumId, int aquaristId) {
        return jdbcTemplate.update(
                "DELETE FROM aquarium_aquarist WHERE aquarium_id = ? AND aquarist_id = ?",
                aquariumId, aquaristId) > 0;
    }

    @Override
    public boolean isAquaristAssigned(int aquariumId, int aquaristId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM aquarium_aquarist WHERE aquarium_id = ? AND aquarist_id = ?",
                Integer.class, aquariumId, aquaristId);
        return count != null && count > 0;
    }

    private static Timestamp toTimestamp(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }

    private static Date toSqlDate(LocalDate value) {
        return value == null ? null : Date.valueOf(value);
    }
}
