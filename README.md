#  Музыкальная школа «Гармония»

Веб-приложение для управления музыкальной школой: личные кабинеты для студентов, преподавателей и администратора,  
система курсов, оценок, тестирования, новостей и галереи.

---

Стек технологий

### Бэкенд (`music-school`)

| Технология | Версия |
|---|---|
| Java | 21 |
| Spring Boot | 3.5 |
| Spring Security + JWT | jjwt 0.12.6 |
| Spring Data JPA | Hibernate |
| PostgreSQL | 16 |
| SpringDoc OpenAPI | 2.8.9 |
| Lombok | latest |
| Maven | 3.x |

### Фронтенд (`music-school-frontend`)

| Технология | Версия |
|---|---|
| React | 19 |
| React Router DOM | 7 |
| Axios | 1.x |
| Vite | 8 |
| Nginx (prod) | alpine |

### Инфраструктура

| Компонент | Описание |
|---|---|
| Docker Compose | Оркестрация 3 сервисов |
| PostgreSQL 16 | База данных |
| Spring Boot App | Бэкенд на порту 8080 |
| Nginx + React | Фронтенд на порту 3000 |

---

## Функциональность

### Публичная часть
- Главная страница с информацией о школе, графиком работы и картой
- Новости школы
- Афиша концертов и мероприятий
- Фотогалерея
- Регистрация и вход в личный кабинет

### Личный кабинет студента
- Просмотр своих курсов и материалов
- Журнал оценок
- Прохождение онлайн-тестов с таймером
- История результатов тестирования
- Редактирование профиля

###  Личный кабинет преподавателя
- Список своих студентов
- Управление курсами: материалы, занятия, тесты
- Выставление оценок
- Создание тестов с вариантами ответов и таймером
- Загрузка учебных материалов (PDF, документы)
- Редактирование профиля

### Личный кабинет администратора
- Управление пользователями (создание, редактирование, отключение)
- Управление предметами и курсами
- Редактирование новостей, афиши и галереи
- Загрузка изображений

---

## Структура проекта

```
music-school-project/
├── docker-compose.yml
├── music-school/                        # Бэкенд
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/music_school/
│       │   ├── config/          # Security, JWT, CORS, Swagger
│       │   ├── controllers/     # REST: Auth, Admin, Teacher, Student
│       │   ├── dto/             # Request / Response DTO
│       │   ├── entities/        # JPA-сущности
│       │   ├── repositories/    # Spring Data JPA
│       │   ├── services/        # Бизнес-логика
│       │   └── exceptions/      # GlobalExceptionHandler
│       └── resources/
│           ├── application.properties
│           └── db/migration/    # Flyway SQL-миграции
└── music-school-frontend/               # Фронтенд
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    └── src/
        ├── api/             # Axios-клиенты (admin, student, teacher, public)
        ├── components/      # DashboardLayout, PublicLayout, Icons
        ├── context/         # AuthContext (JWT + localStorage)
        ├── pages/
        │   ├── public/      # Главная, Новости, Афиша, Галерея
        │   ├── auth/        # Вход, Регистрация
        │   ├── student/     # ЛК студента
        │   ├── teacher/     # ЛК преподавателя
        │   └── admin/       # ЛК администратора
        └── App.jsx          # Роутинг, защита роутов
```

---

## Быстрый старт через Docker

### Требования

- [Docker](https://docs.docker.com/get-docker/) ≥ 24
- [Docker Compose](https://docs.docker.com/compose/) ≥ 2.x

### Запуск

1. Клонировать репозиторий:

```bash
git clone https://github.com/your-username/music-school-project.git
cd music-school-project
```

2. Создать файл переменных окружения:

```bash
cp .env.example .env
# Отредактируйте .env под свои значения
```

3. Собрать и запустить:

```bash
docker compose up --build
```

4. Открыть в браузере:

| Сервис | URL |
|---|---|
| Сайт | http://localhost:3000 |
| API (бэкенд) | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |

---

## 💻 Запуск для разработки

### Бэкенд

Требования: **JDK 21**, **Maven 3.8+**, рабочая БД PostgreSQL

```bash
cd music-school

# Собрать
mvn clean package -DskipTests

# Запустить
mvn spring-boot:run
```

Или через IDE (например IntelliJ IDEA) — запустить `MusicSchoolApplication.java`.

### Фронтенд

Требования: **Node.js 20+**

```bash
cd music-school-frontend

npm install
npm run dev
```

Фронтенд запустится на http://localhost:5173

### Тесты бэкенда

```bash
cd music-school
mvn test
```

---

## Переменные окружения

Создайте файл `.env` в корне проекта на основе `.env.example`:

```env
# База данных
POSTGRES_DB=music_school
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_password

# Spring Boot
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/music_school
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

# JWT
JWT_SECRET=your_very_long_secret_key_min_32_chars
JWT_EXPIRATION=86400000

# Первый администратор (создаётся автоматически при старте)
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=admin_password
ADMIN_FIRST_NAME=Админ
ADMIN_LAST_NAME=Главный
```

---

## API

Полная документация доступна через **Swagger UI** после запуска:

```
http://localhost:8080/swagger-ui.html
```

### Основные маршруты

| Метод | Маршрут | Доступ | Описание |
|---|---|---|---|
| POST | `/auth/login` | Все | Вход, возвращает JWT |
| POST | `/auth/register` | Все | Регистрация |
| GET | `/api/news` | Все | Список новостей |
| GET | `/api/events` | Все | Список мероприятий |
| GET | `/api/gallery` | Все | Фотогалерея |
| * | `/api/admin/**` | ADMIN | Управление школой |
| * | `/api/teacher/**` | TEACHER | ЛК преподавателя |
| * | `/api/student/**` | STUDENT | ЛК студента |

### Авторизация

Все защищённые маршруты требуют заголовок:

```
Authorization: Bearer <your_jwt_token>
```

---

## Роли пользователей

| Роль | Возможности |
|---|---|
| `STUDENT` | Просмотр курсов, оценок, прохождение тестов, редактирование профиля |
| `TEACHER` | Список студентов, управление курсами, оценками, тестами и материалами |
| `ADMIN` | Полный доступ: пользователи, предметы, курсы, контент сайта |

Администратор создаётся автоматически при первом запуске из переменных окружения `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

---

## Хранение файлов

Загруженные файлы (изображения, документы) хранятся в директории `./uploads/` на сервере  
(в Docker примаплен как volume). Структура:

```
uploads/
├── news/
├── events/
├── gallery/
└── courses/
```

---

## Модель данных

```
User ──< Course >── Subject
         |
         ├──< Lesson
         ├──< CourseMaterial
         └──< Test ──< Question ──< AnswerOption
                    |
                    └──< TestAttempt ──< TestAnswer

User ──< Grade ─── Subject / Course / Test

News | Event | GalleryItem  (публичный контент)