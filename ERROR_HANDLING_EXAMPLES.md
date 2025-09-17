# Приклади обробки помилок в Lab3

## Типи помилок

### 1. Валідаційні помилки (Validation Errors)
Повертають HTTP 400 Bad Request з детальним описом помилок валідації.

### 2. Бізнес помилки (Business Logic Errors)  
Повертають HTTP 400 Bad Request з описом бізнес помилки.

### 3. Технічні помилки (Technical Errors)
Повертають HTTP 500 Internal Server Error з загальним описом помилки.

## Приклади тестування

### 1. Валідаційні помилки

#### Неправильний Document
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "ab",
    "documentType": "VACATION_REQUEST",
    "body": "short"
  }'
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for request body",
  "path": "/api/documents",
  "details": [
    "title: Назва документа повинна бути від 3 до 255 символів",
    "body: Тіло документа повинно бути від 10 до 5000 символів"
  ]
}
```

#### Неправильний User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "login": "a",
    "firstName": "1",
    "lastName": "2",
    "department": {
      "departmentCode": "IT"
    }
  }'
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for request body",
  "path": "/api/users",
  "details": [
    "login: Логін повинен бути від 3 до 100 символів",
    "firstName: Ім'я повинно бути від 2 до 100 символів",
    "firstName: Ім'я може містити тільки літери, пробіли, дефіси та апострофи"
  ]
}
```

#### Неправильний Department
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "departmentCode": "a",
    "departmentName": "ab"
  }'
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for request body",
  "path": "/api/departments",
  "details": [
    "departmentCode: Код відділу повинен бути від 2 до 10 символів",
    "departmentCode: Код відділу може містити тільки великі літери та цифри",
    "departmentName: Назва відділу повинна бути від 3 до 255 символів"
  ]
}
```

### 2. Бізнес помилки

#### Документ не знайдено
```bash
curl http://localhost:8080/api/documents/999
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Document Not Found",
  "message": "Document with id 999 not found",
  "path": "/api/documents/999"
}
```

#### Користувач не знайдено
```bash
curl http://localhost:8080/api/users/nonexistent
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "User Not Found",
  "message": "User with login nonexistent not found",
  "path": "/api/users/nonexistent"
}
```

#### Відділ не знайдено
```bash
curl http://localhost:8080/api/departments/INVALID
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Department Not Found",
  "message": "Department with code INVALID not found",
  "path": "/api/departments/INVALID"
}
```

### 3. Параметри валідації

#### Негативний ID
```bash
curl http://localhost:8080/api/documents/-1
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for input parameters",
  "path": "/api/documents/-1",
  "details": [
    "id: ID документа повинен бути позитивним числом"
  ]
}
```

#### Порожній логін
```bash
curl http://localhost:8080/api/users/
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for input parameters",
  "path": "/api/users/",
  "details": [
    "login: Логін користувача не може бути порожнім"
  ]
}
```

### 4. Технічні помилки

#### Неправильний тип документа
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Document",
    "documentType": "INVALID_TYPE",
    "body": "This is a test document body",
    "user": {
      "login": "test.user"
    }
  }'
```

**Відповідь:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/documents"
}
```

## Структура ErrorDto

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Validation failed for request body",
  "path": "/api/documents",
  "details": [
    "field1: Error message 1",
    "field2: Error message 2"
  ]
}
```

### Поля ErrorDto:
- **timestamp** - час виникнення помилки
- **status** - HTTP статус код
- **error** - тип помилки
- **message** - загальне повідомлення про помилку
- **path** - шлях до API endpoint
- **details** - детальний список помилок (опціонально)

## Валідаційні правила

### Document:
- **title**: 3-255 символів, не може бути порожнім
- **body**: 10-5000 символів, не може бути порожнім
- **documentType**: обов'язковий enum
- **user**: обов'язковий зв'язок з User

### User:
- **login**: 3-100 символів, тільки літери, цифри, крапки, підкреслення, дефіси
- **firstName**: 2-100 символів, тільки літери, пробіли, дефіси, апострофи
- **lastName**: 2-100 символів, тільки літери, пробіли, дефіси, апострофи
- **secondName**: до 100 символів, тільки літери, пробіли, дефіси, апострофи

### Department:
- **departmentCode**: 2-10 символів, тільки великі літери та цифри
- **departmentName**: 3-255 символів, не може бути порожнім

## HTTP статус коди

- **200 OK** - успішний запит
- **201 Created** - ресурс успішно створено
- **400 Bad Request** - валідаційні або бізнес помилки
- **404 Not Found** - ресурс не знайдено
- **500 Internal Server Error** - технічні помилки
