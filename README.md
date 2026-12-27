# MPF Labs — каталог книг

Багатомодульний Spring Boot-застосунок (Java 17, Maven): `core` (домен і сервіси),
`persistence` (JPA, Flyway), `web` (MVC, Security, REST, Actuator).

## Збірка і тести

    mvn clean test
    mvn clean package -pl web -am
    java -jar web/target/web-1.0.0-SNAPSHOT.jar

За замовчуванням потрібна PostgreSQL `localhost:5432/mpf_labs` (`mpf_user` / `mpf_pass`).

## Змінні середовища

| Змінна | Призначення |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://HOST:5432/DATABASE` |
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | доступ до БД |
| `APP_BASE_URL` | публічна адреса застосунку |
| `APP_ADMIN_PASSWORD` | пароль облікового запису `admin` |
| `PORT` | порт (Render задає сам) |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `APP_MAIL_ADMIN`, `APP_MAIL_FROM` | SMTP, необов'язково |

## Розгортання

Push у `predeploy` → GitHub Actions (тести, JAR) → гілка `deploy` → Render (Docker).
