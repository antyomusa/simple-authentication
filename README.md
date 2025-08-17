# Spring Boot Authentication with JWT & OAuth2

## Overview
This project demonstrates a secure authentication and authorization system built with Spring Boot, combining **JWT-based authentication** with **OAuth2 login** (Google, GitHub, Facebook, Local).  
It also implements **Role-Based Access Control (RBAC)** for fine-grained endpoint access.

---

## Features
- User registration & login with **JWT authentication**
- OAuth2 login via **Google**
- **Role-Based Access Control (RBAC)** with `USER` and `ADMIN` roles
- Refresh token support
- Centralized security configuration with Spring Security
- **MySQL** as the database

---

## Tech Stack
- Java 17+
- Spring Boot 3+
- Spring Security
- Spring Data JPA (Hibernate)
- MySQL
- OAuth2 Client
- JWT (JSON Web Token)

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3+
- MySQL 8+

---

### Configure Database
Create a database in MySQL:

```sql
CREATE DATABASE simply_db;
```

### Update your application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/simply_db
spring.datasource.username=your_mysql_user
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

---

### Run the Application
mvn spring-boot:run


The application will start on http://localhost:8080.
