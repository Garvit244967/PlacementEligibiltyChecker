
CREATE DATABASE IF NOT EXISTS placement_tracker;

USE placement_tracker;

CREATE TABLE IF NOT EXISTS students (
    roll_no INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cgpa DOUBLE NOT NULL,
    backlogs INT NOT NULL
);

CREATE TABLE IF NOT EXISTS companies (
    name VARCHAR(100) PRIMARY KEY,
    min_cgpa DOUBLE NOT NULL,
    max_backlogs INT NOT NULL
);
