# Secure Login (Servlet MVC)

Simple secure login system using JavaBeans, MVC, servlets, and JSP.

## Requirements
- JDK 11+
- Maven
- Tomcat 9 (optional for external deploy)
- MySQL

## Database Setup
Create a database and table:

```sql
CREATE DATABASE secure_login;

CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL
);
```

Update [src/main/resources/db.properties](src/main/resources/db.properties) with your MySQL credentials.

## Build
```bash
mvn clean package
```

Deploy the generated `secure-login.war` to Tomcat 9, or run via embedded Tomcat:

```bash
mvn -q exec:java
```

To override the port (default 8082):

```bash
mvn -q exec:java -Dtomcat.port=8082
```

## App Routes
- `/login`
- `/register`
- `/welcome`
- `/logout`
