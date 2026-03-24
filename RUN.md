# RUN.md — Campus Store

## Java Version
Java 17

## Database Setup
The application uses **MariaDB**. Create the database manually before starting:

```sql
CREATE DATABASE campusstore;
```

The schema is managed automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).
No manual SQL scripts are required.

## Database Credentials
Credentials are set in `src/main/resources/application.properties`:

```
spring.datasource.url=jdbc:mariadb://localhost:3306/campusstore
spring.datasource.username=lakshay03
spring.datasource.password=password@123
```

Update these values to match your local MariaDB setup before running.

## Starting the Application

### Prerequisites
Ensure you have **Node.js** installed for Tailwind CSS to be installed correctly.

### Starting the Application

```bash
./mvnw spring-boot:run
```

```bash
./mvnw spring-boot:run
```

The application starts on **http://localhost:8080**.

## Admin Login
The admin account is created automatically by `DataSeeder` on first startup (runs only when the users table is empty).

| Field    | Value               |
|----------|---------------------|
| Email    | admin@store.com     |
| Password | admin123            |

## Customer Login
A sample customer account is also seeded automatically:

| Field    | Value               |
|----------|---------------------|
| Email    | lakshay@store.com   |
| Password | password123         |

New customers can also self-register at **http://localhost:8080/register**.

## Seed Data
On first startup `DataSeeder` creates:
- 1 ADMIN user, 1 CUSTOMER user
- 3 categories: Electronics, Books, Clothing
- 8 active products (ensures pagination is demonstrable across page 0 and page 1 with default size=5)

## Security Note
CSRF protection is **enabled**. All POST forms use Thymeleaf `th:action`, which automatically injects the CSRF token. No manual token handling is required.
