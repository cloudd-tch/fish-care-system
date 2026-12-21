INSERT INTO users (name, username, password, role) VALUES ('Olga Owner', 'owner', '1234', 'OWNER');
INSERT INTO users (name, username, password, role) VALUES ('Alex Aquarist', 'alex', '1234', 'AQUARIST');
INSERT INTO users (name, username, password, role) VALUES ('Maria Aquarist', 'maria', '1234', 'AQUARIST');

INSERT INTO aquarium (name, size, salinity, pollution, last_fed_at, last_spawn_check, owner_id)
VALUES ('Freshwater tank', 'MEDIUM', 0.2, 45, DATEADD(HOUR, -10, CURRENT_TIMESTAMP), DATEADD(DAY, -20, CURRENT_DATE),
        (SELECT id FROM users WHERE username = 'owner'));

INSERT INTO aquarium (name, size, salinity, pollution, last_fed_at, last_spawn_check, owner_id)
VALUES ('Sea tank', 'SMALL', 33.0, 10, DATEADD(HOUR, -2, CURRENT_TIMESTAMP), DATEADD(DAY, -3, CURRENT_DATE),
        (SELECT id FROM users WHERE username = 'owner'));


INSERT INTO aquarium_aquarist (aquarium_id, aquarist_id)
VALUES ((SELECT id FROM aquarium WHERE name = 'Freshwater tank'), (SELECT id FROM users WHERE username = 'alex'));
INSERT INTO aquarium_aquarist (aquarium_id, aquarist_id)
VALUES ((SELECT id FROM aquarium WHERE name = 'Sea tank'), (SELECT id FROM users WHERE username = 'alex'));

INSERT INTO fish (name, species, sex, age, length, weight, color, aquarium_id)
VALUES ('Goldie', 'GOLDFISH', 'MALE', 3, 12.0, 150.0, '#ff9a3d', (SELECT id FROM aquarium WHERE name = 'Freshwater tank'));
INSERT INTO fish (name, species, sex, age, length, weight, color, aquarium_id)
VALUES ('Goldy', 'GOLDFISH', 'FEMALE', 3, 11.0, 130.0, '#ffb35c', (SELECT id FROM aquarium WHERE name = 'Freshwater tank'));

INSERT INTO fish (name, species, sex, age, length, weight, color, aquarium_id)
VALUES ('Nemo', 'CLOWNFISH', 'MALE', 2, 8.0, 18.0, '#ff7a2f', (SELECT id FROM aquarium WHERE name = 'Sea tank'));
INSERT INTO fish (name, species, sex, age, length, weight, color, aquarium_id)
VALUES ('Coral', 'CLOWNFISH', 'FEMALE', 2, 9.0, 20.0, '#ff8f4d', (SELECT id FROM aquarium WHERE name = 'Sea tank'));

INSERT INTO notification (owner_id, message, created_at, is_read)
VALUES ((SELECT id FROM users WHERE username = 'owner'), 'Welcome! Test data is loaded.', CURRENT_TIMESTAMP, FALSE);
