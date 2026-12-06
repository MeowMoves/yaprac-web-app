# Blog Backend

Бэкенд-приложение для блога, реализованное на **Spring Framework 6.1 без Spring Boot**
Проект использует Gradle Multi-Project и собирается в WAR-архив для деплоя в сервлет-контейнер

## Стек
* **Java 21** 
* **Spring Framework 6.1**
* **Jakarta**
* **H2 Database**
* **Gradle**
* **MapStruct**
* **Lombok**

## Тестирование
* **JUnit 5** 
* **Mockito**
* **Spring Test**
* **Jayway JsonPath**

## Структура проекта
* `web/blog-rest` — слой контроллеров, конфигурация Spring MVC, CORS и фильтры. Собирается в WAR
* `service-api/int-bus-blog-service-api` — интерфейсы фасада и DTO
* `service-impl/int-bus-blog-service` — реализация фасада
* `service-api/blog-service-api` — интерфейсы сервисов и DTO бизнес-логики
* `service-impl/blog-service` — реализация бизнес-логики

---

## Сборка проекта

Для сборки используется **Gradle Wrapper**, который уже включен в проект

1. Откройте терминал в корневой папке проекта (где находится `settings.gradle`)
2. Выполните команду для полной сборки:
```bash
  ./gradlew clean build
```

## Деплой в сервлет-контейнер
* Приложение собирается в WAR и требует Tomcat 10+

## API
* Бэкенд предоставляет REST API: `http://localhost:8080/api/posts`

### Примеры запросов (cURL)

**1. Получить список постов (с пагинацией и поиском):**
```bash
  curl "http://localhost:8080/api/posts?search=&pageNumber=1&pageSize=5"
```

**2. Создать пост:**
```bash
  curl -X POST "http://localhost:8080/api/posts" \
     -H "Content-Type: application/json" \
     -d '{"title": "Мой пост", "text": "Текст поста...", "tags": ["java", "spring"]}'
```
**3. Получить пост по ID:**
```bash
  curl "http://localhost:8080/api/posts/1"
```

**4. Поставить лайк:**
```bash
  curl -X POST "http://localhost:8080/api/posts/1/likes"
```

**5. Добавить комментарий:**
```bash
  curl -X POST "http://localhost:8080/api/posts/1/comments" \
     -H "Content-Type: application/json" \
     -d '{"text": "Отличный пост!", "postId": 1}'
```