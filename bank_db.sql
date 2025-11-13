-- ---------------------------------------------
-- BANK DATABASE SETUP SCRIPT
-- Save this file as: bank_db.sql
-- ---------------------------------------------

-- 1. Create database
CREATE DATABASE IF NOT EXISTS bank_db;
USE bank_db;

-- 2. Create accounts table
CREATE TABLE IF NOT EXISTS accounts (
    username VARCHAR(50) PRIMARY KEY,
    balance DOUBLE NOT NULL DEFAULT 0
);

-- 3. Create dedicated user for Java application
-- (Skip if you already created it)
CREATE USER IF NOT EXISTS 'bank_user'@'localhost' IDENTIFIED BY 'Bank@123';

-- 4. Grant permissions only to this database
GRANT ALL PRIVILEGES ON bank_db.* TO 'bank_user'@'localhost';
FLUSH PRIVILEGES;

-- 5. Optional sample records
INSERT INTO accounts (username, balance)
VALUES ('sample', 1000),
       ('arvind', 5000);
