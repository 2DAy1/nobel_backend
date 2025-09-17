# API Examples для Lab2

## Основні API Endpoints

### 1. Department API

#### Створити відділ
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "departmentCode": "IT",
    "departmentName": "Відділ інформаційних технологій"
  }'
```

#### Отримати всі відділи
```bash
curl http://localhost:8080/api/departments
```

#### Отримати відділ за кодом
```bash
curl http://localhost:8080/api/departments/IT
```

#### Оновити відділ
```bash
curl -X PUT http://localhost:8080/api/departments/IT \
  -H "Content-Type: application/json" \
  -d '{
    "departmentName": "Оновлена назва відділу"
  }'
```

### 2. User API

#### Створити користувача
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "login": "ivan.petrenko",
    "firstName": "Іван",
    "lastName": "Петренко",
    "secondName": "Миколайович",
    "department": {
      "departmentCode": "IT"
    }
  }'
```

#### Отримати всіх користувачів
```bash
curl http://localhost:8080/api/users
```

#### Отримати користувача за логіном
```bash
curl http://localhost:8080/api/users/ivan.petrenko
```

#### Отримати користувачів відділу
```bash
curl http://localhost:8080/api/users/department/IT
```

### 3. Document API (оновлений)

#### Створити документ
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Заява на відпустку",
    "documentType": "VACATION_REQUEST",
    "body": "Прошу надати мені відпустку",
    "user": {
      "login": "ivan.petrenko"
    }
  }'
```

#### Отримати документи користувача
```bash
curl http://localhost:8080/api/documents/user/ivan.petrenko
```

### 4. Головний API для групування

#### Отримати всі відділи з користувачами та документами
```bash
curl http://localhost:8080/api/departments
```

**Приклад відповіді:**
```json
[
  {
    "depName": "Відділ інформаційних технологій",
    "employees": [
      {
        "name": "Іван Миколайович Петренко",
        "documents": [
          {
            "id": 1,
            "title": "Заява на відпустку",
            "documentType": "VACATION_REQUEST",
            "body": "Прошу надати мені відпустку",
            "createdDate": "2024-01-15T10:30:00",
            "signedDate": null,
            "isSigned": false
          }
        ]
      },
      {
        "name": "Марія Олександрівна Коваленко",
        "documents": []
      }
    ]
  },
  {
    "depName": "Відділ кадрів",
    "employees": [
      {
        "name": "Анна Володимирівна Сидоренко",
        "documents": [
          {
            "id": 4,
            "title": "Заява на навчання",
            "documentType": "TRAINING_REQUEST",
            "body": "Прошу відправити мене на курси",
            "createdDate": "2024-01-16T14:20:00",
            "signedDate": "2024-01-17T09:15:00",
            "isSigned": true
          }
        ]
      }
    ]
  }
]
```

#### Отримати конкретний відділ з користувачами та документами
```bash
curl http://localhost:8080/api/departments/IT
```

## Структура бази даних

### Таблиця departments
- `department_code` (PK) - код відділу
- `department_name` - назва відділу

### Таблиця users
- `login` (PK) - логін користувача
- `first_name` - ім'я
- `last_name` - прізвище
- `second_name` - по батькові
- `department_code` (FK) - код відділу

### Таблиця documents
- `id` (PK) - ідентифікатор документа
- `title` - назва документа
- `document_type` - тип документа
- `body` - тіло документа
- `created_date` - дата створення
- `signed_date` - дата підпису
- `user_login` (FK) - логін користувача

## Зв'язки між таблицями

1. **Department** → **User** (один до багатьох)
   - Один відділ може мати багато користувачів
   - Зв'язок через `department_code`

2. **User** → **Document** (один до багатьох)
   - Один користувач може мати багато документів
   - Зв'язок через `user_login`
