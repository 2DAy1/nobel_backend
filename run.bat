@echo off
echo ========================================
echo   Document Management System
echo ========================================
echo.
echo Запуск Spring Boot додатку...
echo.

REM Перевіряємо чи встановлено Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Помилка: Java не встановлена або не додана до PATH
    echo Будь ласка, встановіть JDK 17 або новішу версію
    pause
    exit /b 1
)

REM Перевіряємо чи встановлено Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Помилка: Maven не встановлений або не доданий до PATH
    echo Будь ласка, встановіть Apache Maven
    pause
    exit /b 1
)

echo Java та Maven знайдені. Запускаємо додаток...
echo.
echo Примітка: Переконайтеся, що PostgreSQL запущений та база даних створена
echo.
echo Натисніть будь-яку клавішу для продовження...
pause >nul

REM Запускаємо додаток
mvn spring-boot:run

echo.
echo Додаток зупинено.
pause
