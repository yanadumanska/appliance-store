INSERT INTO users (name, email, password) VALUES
('Phobos', 'phobos@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Moon', 'moon@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Deimos', 'deimos@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Europa', 'europa@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG');

INSERT INTO employees (id, department) VALUES
((SELECT id FROM users WHERE email = 'phobos@gmail.com'), 'salle'),
((SELECT id FROM users WHERE email = 'moon@gmail.com'), 'salle'),
((SELECT id FROM users WHERE email = 'deimos@gmail.com'), 'security'),
((SELECT id FROM users WHERE email = 'europa@gmail.com'), 'security');