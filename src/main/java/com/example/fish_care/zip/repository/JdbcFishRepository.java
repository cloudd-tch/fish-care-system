package com.example.fish_care.zip.repository;

import com.example.fish_care.zip.model.Fish;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcFishRepository implements FishRepository {

    private static final RowMapper<Fish> FISH_MAPPER = new BeanPropertyRowMapper<>(Fish.class);

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insert;

    public JdbcFishRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("fish")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Fish> findAll() {
        return jdbcTemplate.query("SELECT * FROM fishes ORDER BY id", FISH_MAPPER);
    }

    @Override
    public Optional<Fish> findById(int id) {
        List<Fish> result = jdbcTemplate.query(
                "SELECT * FROM fish WHERE id = ?", FISH_MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public List<Fish> findByAquariumId(int aquariumId) {
        return jdbcTemplate.query(
                "SELECT * FROM fish WHERE aquarium_id = ? ORDER BY id", FISH_MAPPER, aquariumId);
    }

    @Override
    public Fish save(Fish fish) {
        if(fish.getId() == null)
            insertFish(fish);
        else
            updateFish(fish);
        return fish;
    }

    @Override
    public boolean deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM fish WHERE id = ?", id) > 0;
    }

    private void insertFish(Fish fish) {
        Map<String, Object> params = new HashMap<>();
        params.put("name", fish.getName());
        params.put("species", fish.getSpecies().name());
        params.put("sex", fish.getSex().name());
        params.put("age", fish.getAge());
        params.put("length", fish.getLength());
        params.put("weight", fish.getWeight());
        params.put("color", fish.getColor());
        params.put("aquarium_id", fish.getAquariumId());

        Number key = insert.executeAndReturnKey(params);
        fish.setId(key.intValue());
    }

    private void updateFish(Fish fish) {
        String sql = "UPDATE fish SET name = ?, species = ?, sex = ?, age = ?, " +
                "length = ?, weight = ?, color = ?, aquarium_id = ? WHERE id = ?";
        int rows = jdbcTemplate.update(sql,
                fish.getName(),
                fish.getSpecies().name(),
                fish.getSex().name(),
                fish.getAge(),
                fish.getLength(),
                fish.getWeight(),
                fish.getColor(),
                fish.getAquariumId(),
                fish.getId());
        if(rows == 0)
            throw new EmptyResultDataAccessException("Fish not found: id=" + fish.getId(), 1);
    }
}
