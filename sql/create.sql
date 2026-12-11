
DROP DATABASE IF EXISTS gymdb;

CREATE DATABASE gymdb;

USE gymdb;

CREATE TABLE instructor (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            phone VARCHAR(20) NOT NULL
);

CREATE TABLE workout_class (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               name VARCHAR(100) NOT NULL,
                               weekday VARCHAR(20) NOT NULL,
                               start_time TIME NOT NULL,
                               max_spots INT NOT NULL CHECK (max_spots > 0),
                               instructor_id BIGINT NOT NULL,

                               CONSTRAINT fk_workout_instructor
                                   FOREIGN KEY (instructor_id)
                                       REFERENCES instructor(id)
);



INSERT INTO instructor (name, phone) VALUES
                                         ('Anders Andersson', '0701111111'),
                                         ('Erik Eriksson', '0702222222'),
                                         ('Johanna Johansson', '0703333333');

INSERT INTO workout_class
(name, weekday, start_time, max_spots, instructor_id)
VALUES
    ('Yoga', 'Monday', '09:00:00', 20, 1),
    ('Spinning', 'Tuesday', '10:00:00', 15, 1),
    ('Boxning', 'Wednesday', '17:00:00', 12, 2),
    ('Pilates', 'Friday', '18:00:00', 10, 2);

