# Blog backend

Бэкенд для приложения-блога.

## Стек
- Java 21
- Spring Boot 3.5
- PostgreSQL
- Lombok
- Jackson 2
- Gradle
- JUnit 5
- Liquibase
- Testcontainers
- HikariCP
- Docker

## Переменные окружения

`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` передаются приложению из
`docker-compose.yml`.

## Сборка и запуск

```bash
docker compose down
./gradlew bootJar
docker compose up --build --wait -d
docker logs -f my-blog-back-container
```

## Вход в БД в докере
```bash
docker exec -it blog-db psql -U blog_user -d blog
```

## Тесты

```bash
./gradlew test
```

Интеграционные тесты (DAO и MVC) поднимают реальный PostgreSQL через Testcontainers, поэтому нужен запущенный Docker.
Тесты сервисов используют Spring Boot Test с моками репозиториев, и Docker не требуют.

## Осторожно! Сборка и запуск с удалением тома базы данных, только для удобства разработки!

```bash 
docker compose down -v
./gradlew bootJar
docker compose up --build --wait -d
docker logs -f my-blog-back-container
```

## Использование
Базовый URL: `http://localhost:8080`.

Пример:
```bash
curl -X POST http://localhost:8080/api/posts \
  -H 'Content-Type: application/json' \
  -d '{"title":"Пост","text":"Текст поста","tags":["tag_1"]}'
```