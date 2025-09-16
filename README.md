# Document Management System

Spring Boot додаток для електронного документообігу персоналу компанії.

## Опис проекту

Система надає REST API для управління документами персоналу, включаючи створення, редагування, видалення та пошук документів за різними критеріями.

## Технології

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **PostgreSQL**
- **Maven**

## Встановлення та запуск

### Передумови

1. **Java Development Kit (JDK) 17** або новіша версія
2. **PostgreSQL** база даних
3. **Maven** для управління залежностями

### Налаштування бази даних

1. Встановіть PostgreSQL
2. Створіть базу даних:
   ```sql
   CREATE DATABASE document_management_db;
   ```
3. Оновіть налаштування в `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/document_management_db
   spring.datasource.username=ваш_логін
   spring.datasource.password=ваш_пароль
   ```

### Запуск додатку

1. Клонуйте репозиторій
2. Перейдіть в директорію проекту
3. Запустіть додаток:
   ```bash
   mvn spring-boot:run
   ```

Додаток буде доступний за адресою: `http://localhost:8080`

## API Endpoints

### Основні операції з документами

#### 1. Створити новий документ
```http
POST /api/documents
Content-Type: application/json

{
  "title": "Заява на відпустку",
  "documentType": "VACATION_REQUEST",
  "body": "Прошу надати мені відпустку з 15.01.2024 по 29.01.2024",
  "documentUser": "ivan.petrenko"
}
```

#### 2. Отримати документ за ID
```http
GET /api/documents/{id}
```

#### 3. Оновити документ
```http
PUT /api/documents/{id}
Content-Type: application/json

{
  "title": "Оновлена заява на відпустку",
  "body": "Оновлений текст заяви",
  "sign": true
}
```

#### 4. Видалити документ
```http
DELETE /api/documents/{id}
```

#### 5. Отримати всі документи користувача
```http
GET /api/documents/user/{username}
```

#### 6. Отримати підписані/непідписані документи користувача
```http
GET /api/documents/user/{username}/signed/{true|false}
```

#### 7. Отримати документи за проміжком дат
```http
GET /api/documents/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
```

#### 8. Отримати всі документи
```http
GET /api/documents
```

#### 9. Отримати типи документів
```http
GET /api/documents/types
```

## Типи документів

- `VACATION_REQUEST` - Заява на відпустку
- `EMPLOYMENT_REQUEST` - Заява на приймання до роботи
- `RESIGNATION_REQUEST` - Заява на звільнення
- `SICK_LEAVE_REQUEST` - Заява на лікарняний
- `BUSINESS_TRIP_REQUEST` - Заява на відрядження
- `SALARY_REVIEW_REQUEST` - Заява на перегляд зарплати
- `EQUIPMENT_REQUEST` - Заява на отримання обладнання
- `TRAINING_REQUEST` - Заява на навчання
- `OTHER` - Інший тип документа

## Структура документа

```json
{
  "id": 1,
  "title": "Заява на відпустку",
  "documentType": "VACATION_REQUEST",
  "body": "Текст документа",
  "createdDate": "2024-01-15T10:30:00",
  "signedDate": "2024-01-16T14:20:00",
  "documentUser": "ivan.petrenko"
}
```

## Приклади використання

### Створення заяви на відпустку
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Заява на відпустку",
    "documentType": "VACATION_REQUEST",
    "body": "Прошу надати мені щорічну відпустку з 15.01.2024 по 29.01.2024 року.",
    "documentUser": "maria.kovalenko"
  }'
```

### Пошук документів користувача
```bash
curl http://localhost:8080/api/documents/user/maria.kovalenko
```

### Пошук непідписаних документів
```bash
curl http://localhost:8080/api/documents/user/maria.kovalenko/signed/false
```

### Підписання документа
```bash
curl -X PUT http://localhost:8080/api/documents/1 \
  -H "Content-Type: application/json" \
  -d '{"sign": true}'
```

## Розробка

### Структура проекту
```
src/
├── main/
│   ├── java/
│   │   └── com/nobel/documentmanagement/
│   │       ├── DocumentManagementApplication.java
│   │       ├── controller/
│   │       │   └── DocumentController.java
│   │       ├── model/
│   │       │   ├── Document.java
│   │       │   └── DocumentType.java
│   │       └── repository/
│   │           └── DocumentRepository.java
│   └── resources/
│       └── application.properties
└── test/
```

### Тестування
```bash
mvn test
```

## Автор

Розроблено в рамках лабораторної роботи №1 з Spring Boot.

## Ліцензія

Цей проект розроблено в навчальних цілях.
