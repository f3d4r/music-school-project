--  users

CREATE TABLE IF NOT EXISTS users (
    id         BIGSERIAL    PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    phone      VARCHAR(20),
    role       VARCHAR(20)  NOT NULL,   -- STUDENT | TEACHER | ADMIN
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);


--  subjects

CREATE TABLE IF NOT EXISTS subjects (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT
);


--  course  (JPA: @Table name = "course")

CREATE TABLE IF NOT EXISTS course (
    id          BIGSERIAL    PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    subject_id  BIGINT NOT NULL REFERENCES subjects(id) ON DELETE RESTRICT,
    teacher_id  BIGINT NOT NULL REFERENCES users(id)    ON DELETE RESTRICT
);

-- ManyToMany: course <-> students
CREATE TABLE IF NOT EXISTS course_students (
    course_id  BIGINT NOT NULL REFERENCES course(id)  ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES users(id)   ON DELETE CASCADE,
    PRIMARY KEY (course_id, student_id)
);


--  lessons

CREATE TABLE IF NOT EXISTS lessons (
    id         BIGSERIAL    PRIMARY KEY,
    teacher_id BIGINT NOT NULL REFERENCES users(id)    ON DELETE RESTRICT,
    subject_id BIGINT NOT NULL REFERENCES subjects(id) ON DELETE RESTRICT,
    starts_at  TIMESTAMP    NOT NULL,
    ends_at    TIMESTAMP    NOT NULL,
    classroom  VARCHAR(255),
    type       VARCHAR(50)  NOT NULL   -- LessonType enum
);

-- ManyToMany: lesson <-> students
CREATE TABLE IF NOT EXISTS lesson_students (
    lesson_id  BIGINT NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES users(id)   ON DELETE CASCADE,
    PRIMARY KEY (lesson_id, student_id)
);


--  course_materials

CREATE TABLE IF NOT EXISTS course_materials (
    id          BIGSERIAL    PRIMARY KEY,
    course_id   BIGINT NOT NULL REFERENCES course(id) ON DELETE CASCADE,
    title       VARCHAR(255) NOT NULL,
    text        TEXT,
    file_path   VARCHAR(500),
    order_index INT          NOT NULL DEFAULT 0
);


--  tests

CREATE TABLE IF NOT EXISTS tests (
    id                   BIGSERIAL    PRIMARY KEY,
    course_id            BIGINT NOT NULL REFERENCES course(id) ON DELETE CASCADE,
    title                VARCHAR(255) NOT NULL,
    time_limit_minutes   INT          NOT NULL DEFAULT 0
);


--  questions

CREATE TABLE IF NOT EXISTS questions (
    id      BIGSERIAL   PRIMARY KEY,
    test_id BIGINT NOT NULL REFERENCES tests(id) ON DELETE CASCADE,
    text    TEXT   NOT NULL,
    type    VARCHAR(50) NOT NULL   -- QuestionType enum
);


--  answer_options

CREATE TABLE IF NOT EXISTS answer_options (
    id          BIGSERIAL PRIMARY KEY,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    text        TEXT,
    is_correct  BOOLEAN NOT NULL DEFAULT FALSE
);


--  grades

CREATE TABLE IF NOT EXISTS grades (
    id         BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    teacher_id BIGINT NOT NULL REFERENCES users(id)    ON DELETE RESTRICT,
    subject_id BIGINT NOT NULL REFERENCES subjects(id) ON DELETE RESTRICT,
    course_id  BIGINT          REFERENCES course(id)   ON DELETE SET NULL,
    test_id    BIGINT          REFERENCES tests(id)    ON DELETE SET NULL,
    lesson_id  BIGINT          REFERENCES lessons(id)  ON DELETE SET NULL,
    value      INT    NOT NULL CHECK (value BETWEEN 1 AND 5),
    comment    TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);


--  test_attempts

CREATE TABLE IF NOT EXISTS test_attempts (
    id           BIGSERIAL PRIMARY KEY,
    test_id      BIGINT NOT NULL REFERENCES tests(id) ON DELETE CASCADE,
    student_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    score        INT    NOT NULL DEFAULT 0,
    teacher_grade INT,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);


--  test_answers

CREATE TABLE IF NOT EXISTS test_answers (
    id               BIGSERIAL PRIMARY KEY,
    test_attempt_id  BIGINT NOT NULL REFERENCES test_attempts(id)  ON DELETE CASCADE,
    question_id      BIGINT NOT NULL REFERENCES questions(id)       ON DELETE CASCADE,
    answer_option_id BIGINT NOT NULL REFERENCES answer_options(id)  ON DELETE CASCADE
);


--  news

CREATE TABLE IF NOT EXISTS news (
    id         BIGSERIAL    PRIMARY KEY,
    title      VARCHAR(255) NOT NULL,
    content    TEXT         NOT NULL,
    author_id  BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    image_path VARCHAR(500),
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);


--  events

CREATE TABLE IF NOT EXISTS events (
    id          BIGSERIAL    PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    event_date  TIMESTAMP    NOT NULL,
    location    VARCHAR(255),
    author_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    image_path  VARCHAR(500),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);


--  gallery_items

CREATE TABLE IF NOT EXISTS gallery_items (
    id          BIGSERIAL    PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    image_path  VARCHAR(500) NOT NULL,
    author_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);


--  Indexes

CREATE INDEX IF NOT EXISTS idx_course_teacher         ON course(teacher_id);
CREATE INDEX IF NOT EXISTS idx_course_subject         ON course(subject_id);
CREATE INDEX IF NOT EXISTS idx_lessons_teacher        ON lessons(teacher_id);
CREATE INDEX IF NOT EXISTS idx_lessons_starts_at      ON lessons(starts_at);
CREATE INDEX IF NOT EXISTS idx_grades_student         ON grades(student_id);
CREATE INDEX IF NOT EXISTS idx_grades_subject         ON grades(subject_id);
CREATE INDEX IF NOT EXISTS idx_grades_course          ON grades(course_id);
CREATE INDEX IF NOT EXISTS idx_test_attempts_student  ON test_attempts(student_id);
CREATE INDEX IF NOT EXISTS idx_test_attempts_test     ON test_attempts(test_id);
CREATE INDEX IF NOT EXISTS idx_questions_test         ON questions(test_id);
CREATE INDEX IF NOT EXISTS idx_answer_options_question ON answer_options(question_id);
CREATE INDEX IF NOT EXISTS idx_news_created_at        ON news(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_events_event_date      ON events(event_date);