-- SQL скрипт для створення бази даних та користувача PostgreSQL
-- Виконайте цей скрипт від імені суперкористувача PostgreSQL

-- Створення бази даних
CREATE DATABASE document_management_db;

-- Створення користувача (опціонально)
-- CREATE USER doc_user WITH PASSWORD 'doc_password';

-- Надання прав користувачу на базу даних
-- GRANT ALL PRIVILEGES ON DATABASE document_management_db TO doc_user;

-- Підключення до створеної бази даних
\c document_management_db;

-- Створення таблиці documents (буде створена автоматично Spring Boot, але можна створити вручну)
CREATE TABLE IF NOT EXISTS departments (
    department_code VARCHAR(10) PRIMARY KEY,
    department_name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    login VARCHAR(100) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    second_name VARCHAR(100),
    department_code VARCHAR(10) NOT NULL REFERENCES departments(department_code)
);

CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    body TEXT NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    signed_date TIMESTAMP NULL,
    user_login VARCHAR(100) NOT NULL REFERENCES users(login)
);

-- Створення індексів для покращення продуктивності
CREATE INDEX IF NOT EXISTS idx_users_department ON users(department_code);
CREATE INDEX IF NOT EXISTS idx_documents_user ON documents(user_login);
CREATE INDEX IF NOT EXISTS idx_documents_type ON documents(document_type);
CREATE INDEX IF NOT EXISTS idx_documents_created_date ON documents(created_date);
CREATE INDEX IF NOT EXISTS idx_documents_signed_date ON documents(signed_date);

-- Коментарі до таблиці та колонок
COMMENT ON TABLE documents IS 'Таблиця для зберігання документів електронного документообігу';
COMMENT ON COLUMN documents.id IS 'Унікальний ідентифікатор документа';
COMMENT ON COLUMN documents.title IS 'Назва документа';
COMMENT ON COLUMN documents.document_type IS 'Тип документа (enum)';
COMMENT ON COLUMN documents.body IS 'Основний текст документа';
COMMENT ON COLUMN documents.created_date IS 'Дата створення документа';
COMMENT ON COLUMN documents.signed_date IS 'Дата підпису документа (NULL якщо не підписаний)';
COMMENT ON COLUMN documents.document_user IS 'Логін користувача документа';

-- Приклад вставки тестових даних
INSERT INTO departments (department_code, department_name) VALUES
('IT', 'Відділ інформаційних технологій'),
('HR', 'Відділ кадрів'),
('FIN', 'Фінансовий відділ'),
('MKT', 'Маркетинговий відділ');

INSERT INTO users (login, first_name, last_name, second_name, department_code) VALUES
('ivan.petrenko', 'Іван', 'Петренко', 'Миколайович', 'IT'),
('maria.kovalenko', 'Марія', 'Коваленко', 'Олександрівна', 'IT'),
('oleksandr.shevchenko', 'Олександр', 'Шевченко', 'Ігорович', 'IT'),
('anna.sydorenko', 'Анна', 'Сидоренко', 'Володимирівна', 'HR'),
('petro.melnyk', 'Петро', 'Мельник', 'Сергійович', 'FIN');

INSERT INTO documents (title, document_type, body, user_login) VALUES
('Заява на відпустку', 'VACATION_REQUEST', 'Прошу надати мені щорічну відпустку з 15.01.2024 по 29.01.2024 року.', 'ivan.petrenko'),
('Заява на приймання до роботи', 'EMPLOYMENT_REQUEST', 'Прошу розглянути мою кандидатуру на посаду Java Developer.', 'maria.kovalenko'),
('Заява на обладнання', 'EQUIPMENT_REQUEST', 'Прошу надати мені новий робочий ноутбук для виконання завдань.', 'oleksandr.shevchenko'),
('Заява на навчання', 'TRAINING_REQUEST', 'Прошу відправити мене на курси з Spring Boot.', 'anna.sydorenko'),
('Заява на перегляд зарплати', 'SALARY_REVIEW_REQUEST', 'Прошу переглянути мою заробітну плату.', 'petro.melnyk');
