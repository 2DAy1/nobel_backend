# Тестування Liquibase міграцій

## Передумови

1. PostgreSQL запущений
2. База даних `document_management_db` створена
3. Користувач `postgres` має права на створення таблиць

## Кроки тестування

### 1. Підготовка бази даних

```bash
# Підключення до PostgreSQL
psql -U postgres

# Створення бази даних (якщо не існує)
CREATE DATABASE document_management_db;

# Підключення до бази даних
\c document_management_db;

# Створення схеми be
CREATE SCHEMA IF NOT EXISTS be;
```

### 2. Запуск додатку

```bash
# Запуск Spring Boot додатку
mvn spring-boot:run
```

### 3. Перевірка виконаних міграцій

```sql
-- Підключення до бази даних
\c document_management_db;

-- Перевірка виконаних міграцій
SELECT id, author, filename, dateexecuted, exectype, description 
FROM be.databasechangelog 
ORDER BY dateexecuted;

-- Перевірка створених таблиць
SELECT table_name, table_schema 
FROM information_schema.tables 
WHERE table_schema = 'be' 
ORDER BY table_name;
```

### 4. Перевірка структури таблиць

```sql
-- Структура таблиці documents
\d be.documents;

-- Структура таблиці departments
\d be.departments;

-- Структура таблиці users
\d be.users;
```

### 5. Перевірка тестових даних

```sql
-- Перевірка відділів
SELECT * FROM be.departments;

-- Перевірка користувачів
SELECT * FROM be.users;

-- Перевірка документів
SELECT * FROM be.documents;
```

### 6. Перевірка обмежень (constraints)

```sql
-- Перевірка check constraints для documents
SELECT conname, consrc 
FROM pg_constraint 
WHERE conrelid = 'be.documents'::regclass 
AND contype = 'c';

-- Перевірка foreign keys
SELECT 
    tc.constraint_name, 
    tc.table_name, 
    kcu.column_name, 
    ccu.table_name AS foreign_table_name,
    ccu.column_name AS foreign_column_name 
FROM 
    information_schema.table_constraints AS tc 
    JOIN information_schema.key_column_usage AS kcu
      ON tc.constraint_name = kcu.constraint_name
      AND tc.table_schema = kcu.table_schema
    JOIN information_schema.constraint_column_usage AS ccu
      ON ccu.constraint_name = tc.constraint_name
      AND ccu.table_schema = tc.table_schema
WHERE tc.constraint_type = 'FOREIGN KEY' 
AND tc.table_schema = 'be';
```

### 7. Тестування API endpoints

```bash
# Перевірка відділів
curl http://localhost:8080/api/departments

# Перевірка користувачів
curl http://localhost:8080/api/users

# Перевірка документів
curl http://localhost:8080/api/documents

# Перевірка групування по відділах
curl http://localhost:8080/api/departments
```

## Очікувані результати

### Таблиця departments:
```
 department_code |           department_name            
-----------------+-------------------------------------
 FIN             | Фінансовий відділ
 HR              | Відділ кадрів
 IT              | Відділ інформаційних технологій
 MKT             | Маркетинговий відділ
```

### Таблиця users:
```
      login      | first_name | last_name  | second_name | department_code 
-----------------+------------+------------+-------------+-----------------
 anna.sydorenko  | Анна       | Сидоренко  | Володимирівна| HR
 ivan.petrenko   | Іван       | Петренко   | Миколайович | IT
 maria.kovalenko | Марія      | Коваленко  | Олександрівна| IT
 oleksandr.shevchenko | Олександр | Шевченко | Ігорович    | IT
 petro.melnyk    | Петро      | Мельник    | Сергійович  | FIN
```

### Таблиця documents:
```
 id |           title            | document_type     | body | created_date | signed_date | user_login 
----+----------------------------+-------------------+------+--------------+-------------+------------
  1 | Заява на відпустку         | VACATION_REQUEST  | ...  | 2024-01-15   |             | ivan.petrenko
  2 | Заява на приймання до роботи| EMPLOYMENT_REQUEST| ...  | 2024-01-15   |             | maria.kovalenko
  3 | Заява на обладнання        | EQUIPMENT_REQUEST | ...  | 2024-01-15   |             | oleksandr.shevchenko
```

## Можливі проблеми та рішення

### Проблема: "Schema 'be' does not exist"
**Рішення:** Виконайте SQL скрипт створення схеми:
```sql
CREATE SCHEMA IF NOT EXISTS be;
```

### Проблема: "Permission denied for schema be"
**Рішення:** Надайте права користувачу:
```sql
GRANT ALL PRIVILEGES ON SCHEMA be TO postgres;
```

### Проблема: "Table already exists"
**Рішення:** Перевірте таблицю міграцій:
```sql
SELECT * FROM be.databasechangelog WHERE id = '1.1-create-documents-table';
```

### Проблема: "Foreign key constraint fails"
**Рішення:** Перевірте порядок виконання міграцій та наявність залежних записів.

## Перевірка продуктивності

```sql
-- Аналіз таблиць
ANALYZE be.documents;
ANALYZE be.users;
ANALYZE be.departments;

-- Перевірка використання індексів
EXPLAIN (ANALYZE, BUFFERS) 
SELECT * FROM be.documents 
WHERE user_login = 'ivan.petrenko';
```

## Очищення тестових даних

```sql
-- Видалення тестових даних (якщо потрібно)
DELETE FROM be.documents WHERE user_login IN ('ivan.petrenko', 'maria.kovalenko', 'oleksandr.shevchenko');
DELETE FROM be.users WHERE login IN ('ivan.petrenko', 'maria.kovalenko', 'oleksandr.shevchenko', 'anna.sydorenko', 'petro.melnyk');
DELETE FROM be.departments WHERE department_code IN ('IT', 'HR', 'FIN', 'MKT');
```
