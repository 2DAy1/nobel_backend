-- SQL скрипт для створення схеми be та налаштування Liquibase
-- Виконайте цей скрипт від імені суперкористувача PostgreSQL

-- Створення бази даних (якщо не існує)
-- CREATE DATABASE document_management_db;

-- Підключення до бази даних
\c document_management_db;

-- Створення схеми be
CREATE SCHEMA IF NOT EXISTS be;

-- Надання прав користувачу postgres на схему be
GRANT ALL PRIVILEGES ON SCHEMA be TO postgres;

-- Створення таблиці для відстеження міграцій Liquibase (створюється автоматично)
-- CREATE TABLE IF NOT EXISTS be.databasechangelog (
--     id VARCHAR(255) NOT NULL,
--     author VARCHAR(255) NOT NULL,
--     filename VARCHAR(255) NOT NULL,
--     dateexecuted TIMESTAMP NOT NULL,
--     orderexecuted INTEGER NOT NULL,
--     exectype VARCHAR(10) NOT NULL,
--     md5sum VARCHAR(35),
--     description VARCHAR(255),
--     comments VARCHAR(255),
--     tag VARCHAR(255),
--     liquibase VARCHAR(20),
--     contexts VARCHAR(255),
--     labels VARCHAR(255),
--     deployment_id VARCHAR(10)
-- );

-- CREATE TABLE IF NOT EXISTS be.databasechangeloglock (
--     id INTEGER NOT NULL,
--     locked BOOLEAN NOT NULL,
--     lockgranted TIMESTAMP,
--     lockedby VARCHAR(255),
--     PRIMARY KEY (id)
-- );

-- Коментарі
COMMENT ON SCHEMA be IS 'Backend schema for document management system';

-- Перевірка створеної схеми
SELECT schema_name 
FROM information_schema.schemata 
WHERE schema_name = 'be';
