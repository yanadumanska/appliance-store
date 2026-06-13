INSERT INTO users (id, name, email, password, role) VALUES
(1, 'Phobos', 'phobos@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_EMPLOYEE'),
(2, 'Moon', 'moon@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_EMPLOYEE'),
(3, 'Deimos', 'deimos@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_EMPLOYEE'),
(4, 'Europa', 'europa@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_EMPLOYEE');

INSERT INTO employees (id, department) VALUES (1, 'salle');
INSERT INTO employees (id, department) VALUES (2, 'salle');
INSERT INTO employees (id, department) VALUES (3, 'security');
INSERT INTO employees (id, department) VALUES (4, 'security');


INSERT INTO users (id, name, email, password, role) VALUES
(13, 'Administrator', 'admin', '$2a$10$7Z8Z/MvK8I6m6bKB8jG7MebepmG3H2V7BvR9yJg01K9B1pZ2iXm7G', 'ROLE_ADMIN');
