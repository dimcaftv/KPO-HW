# HW3 - ВышBuild

## Структура

- `gateway` - Публичный api на порту 8080
- `store` - Хранение артефактов и информации о сдаче
- `analyze` - Анализ артефактов и хранение отчетов
- `common` - набор DTO для связи сервисов

## Публичный api

- `/swagger-ui/index.html` - структура api всех микросервисов
- `/api/submissions/submit` - POST метод для сдачи работ, параметры: `studentId`, `assignmentId`, `multipart file`
- `/api/assignments/{assignmentId}/reports` - отчеты по всем работам для задания с `assignmentId`

Пример отправки задания:

```bash
curl -F "studentId=ivanov" -F "assignmentId=hw-1" -F "file=@main.c" http://localhost:8080/api/submissions/submit
```

Пример получения отчетов:

```bash
curl http://localhost:8080/api/assignments/hw-1/reports
```

## Сценарий сдачи end-to-end

1. отправка POST запроса на `/api/submissions/submit`
2. gateway -> store: `POST /api/submissions/save` - сохранение артефакта и метаданных
3. gateway -> analyze: `POST /api/reports/create` - старт анализа файла
4. analyze -> store: `GET /api/submissions/{id}` - получение информации о сдаче
5. analyze -> store: `GET /api/artifacts/{artifactId}` - получение артефакта
6. analyze создает отчет и возвращает клиенту

## Недоступность сервисов

- недоступен store: возвращается ошибка `Store is unavailable`, ничего не сохраняется
- недоступен analyze: файл сохраняется, и возвращается ошибка `Analyze is unavailable`

## Алгоритм сборки

- Все отправленные файлы воспринимаются как файлы с C кодом
- В качестве проверки запускается gcc для попытки компиляции файла
- В отчете выводится соответствующий лог компилятора

## Использование ИИ

- Настройка multi stage сборки docker и приватной сети для микросервисов в docker compose
- Настройка эндпоинтов и конфигурация Spring приложения
- Реализация класса для запуска gcc компилятора
- Настройка Swagger для просмотра api всех сервисов
- Написание тестов
- Обработка сетевых ошибок
