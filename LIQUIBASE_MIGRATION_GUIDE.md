# Liquibase Migration Guide для Lab4

## Огляд

Цей проект використовує Liquibase для управління міграціями бази даних. Всі таблиці створюються в схемі `be`.

## Структура міграцій

### Файли міграцій:
- `db.changelog-master.xml` - головний файл, який включає всі інші міграції
- `db.changelog-1.0-create-schema.xml` - створення схеми `be`
- `db.changelog-1.1-create-documents-table.xml` - створення таблиці документів
- `db.changelog-1.2-create-departments-table.xml` - створення таблиці відділів
- `db.changelog-1.3-create-users-table.xml` - створення таблиці користувачів

## Налаштування

### 1. Залежність в pom.xml
```xml
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>
```

### 2. Налаштування в application.properties
```properties
spring.liquibase.change-log=classpath:liquibase/db.changelog-master.xml
spring.liquibase.default-schema=be
spring.liquibase.drop-first=false

# Відключаємо Hibernate DDL
spring.jpa.hibernate.ddl-auto=none
```

## Структура бази даних

### Схема `be` містить наступні таблиці:

#### 1. Таблиця `documents`
```sql
CREATE TABLE be.documents (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    body TEXT NOT NULL,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    signed_date TIMESTAMP NULL,
    user_login VARCHAR(100) NOT NULL REFERENCES be.users(login)
);
```

**Check Constraints:**
- `chk_document_type` - перевіряє валідність типу документа
- `chk_title_length` - перевіряє довжину назви (3-255 символів)
- `chk_body_length` - перевіряє довжину тіла документа (10-5000 символів)

**Індекси:**
- `idx_documents_user_login` - по user_login
- `idx_documents_type` - по document_type
- `idx_documents_created_date` - по created_date
- `idx_documents_signed_date` - по signed_date

#### 2. Таблиця `departments`
```sql
CREATE TABLE be.departments (
    department_code VARCHAR(10) PRIMARY KEY,
    department_name VARCHAR(255) NOT NULL
);
```

**Check Constraints:**
- `chk_department_code_format` - перевіряє формат коду (тільки великі літери та цифри)
- `chk_department_name_length` - перевіряє довжину назви (3-255 символів)

**Індекси:**
- `idx_departments_name` - по department_name

#### 3. Таблиця `users`
```sql
CREATE TABLE be.users (
    login VARCHAR(100) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    second_name VARCHAR(100),
    department_code VARCHAR(10) NOT NULL REFERENCES be.departments(department_code)
);
```

**Check Constraints:**
- `chk_login_format` - перевіряє формат логіну (літери, цифри, крапки, підкреслення, дефіси)
- `chk_first_name_format` - перевіряє формат імені
- `chk_last_name_format` - перевіряє формат прізвища
- `chk_second_name_format` - перевіряє формат по батькові

**Індекси:**
- `idx_users_department` - по department_code
- `idx_users_last_name` - по last_name
- `idx_users_first_name` - по first_name

**Foreign Keys:**
- `fk_users_department` - зв'язок з таблицею departments
- `fk_documents_user` - зв'язок з таблицею documents

## Типи документів

Система підтримує наступні типи документів:
- `VACATION_REQUEST` - Заява на відпустку
- `EMPLOYMENT_REQUEST` - Заява на приймання до роботи
- `RESIGNATION_REQUEST` - Заява на звільнення
- `SICK_LEAVE_REQUEST` - Заява на лікарняний
- `BUSINESS_TRIP_REQUEST` - Заява на відрядження
- `SALARY_REVIEW_REQUEST` - Заява на перегляд зарплати
- `EQUIPMENT_REQUEST` - Заява на отримання обладнання
- `TRAINING_REQUEST` - Заява на навчання
- `OTHER` - Інший тип документа

## Тестові дані

Міграції включають тестові дані:

### Відділи:
- IT - Відділ інформаційних технологій
- HR - Відділ кадрів
- FIN - Фінансовий відділ
- MKT - Маркетинговий відділ

### Користувачі:
- ivan.petrenko - Іван Миколайович Петренко (IT)
- maria.kovalenko - Марія Олександрівна Коваленко (IT)
- oleksandr.shevchenko - Олександр Ігорович Шевченко (IT)
- anna.sydorenko - Анна Володимирівна Сидоренко (HR)
- petro.melnyk - Петро Сергійович Мельник (FIN)

### Документи:
- Заява на відпустку (ivan.petrenko)
- Заява на приймання до роботи (maria.kovalenko)
- Заява на обладнання (oleksandr.shevchenko)

## Запуск міграцій

Міграції автоматично виконуються при запуску Spring Boot додатку. Liquibase перевіряє, які зміни ще не були застосовані, і виконує тільки нові міграції.

### Перевірка статусу міграцій:
```bash
# Підключення до PostgreSQL
psql -U postgres -d document_management_db

# Перевірка таблиці Liquibase
SELECT * FROM be.databasechangelog ORDER BY dateexecuted DESC;
```

## Rollback (відкат міграцій)

Кожна міграція містить rollback інструкції для відкату змін:

```xml
<rollback>
    <dropTable tableName="documents" schemaName="be"/>
</rollback>
```

## Додавання нових міграцій

Для додавання нових міграцій:

1. Створіть новий changelog файл (наприклад, `db.changelog-1.4-new-feature.xml`)
2. Додайте include в `db.changelog-master.xml`:
```xml
<include file="db.changelog-1.4-new-feature.xml" relativeToChangelogFile="true"/>
```

## Переваги використання Liquibase

1. **Версіонування БД** - всі зміни версіонуються та відстежуються
2. **Rollback** - можливість відкату змін
3. **Контроль** - контроль над структурою БД
4. **Тестові дані** - включення тестових даних в міграції
5. **Check Constraints** - додавання бізнес правил на рівні БД
6. **Індекси** - автоматичне створення індексів для продуктивності

## Troubleshooting

### Проблема: Міграції не виконуються
**Рішення:** Перевірте:
- Правильність шляху до changelog файлу
- Доступ до бази даних
- Права користувача на створення таблиць

### Проблема: Конфлікт з Hibernate DDL
**Рішення:** Встановіть `spring.jpa.hibernate.ddl-auto=none`

### Проблема: Помилки валідації
**Рішення:** Перевірте check constraints та foreign keys
