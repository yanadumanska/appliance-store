INSERT INTO users (name, email, password) VALUES
('Mercury', 'mercury@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Venus', 'venus@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Earth', 'earth@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Mars', 'iamgod@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Jupiter', 'jupiter@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Saturn', 'saturn@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Uranus', 'uranus@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Neptune', 'neptune@gmail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG'),
('Administrator', 'admin', '$2a$10$7Z8Z/MvK8I6m6bKB8jG7MebepmG3H2V7BvR9yJg01K9B1pZ2iXm7G');

INSERT INTO clients (id, card) VALUES
((SELECT id FROM users WHERE email = 'mercury@gmail.com'), '5326-1111'),
((SELECT id FROM users WHERE email = 'venus@gmail.com'), '5326-2222'),
((SELECT id FROM users WHERE email = 'earth@gmail.com'), '5326-3333'),
((SELECT id FROM users WHERE email = 'iamgod@gmail.com'), '5326-4444'),
((SELECT id FROM users WHERE email = 'jupiter@gmail.com'), '5326-5555'),
((SELECT id FROM users WHERE email = 'saturn@gmail.com'), '5326-6666'),
((SELECT id FROM users WHERE email = 'uranus@gmail.com'), '5326-7777'),
((SELECT id FROM users WHERE email = 'neptune@gmail.com'), '5326-8888');