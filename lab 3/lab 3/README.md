# Cart JSP Application - Database Setup & Deployment

## Prerequisites
1. **MySQL Server** - Running on localhost:3306
2. **Apache Tomcat** - Version 10.x or later (for Jakarta EE compatibility)
3. **Java 17+**

## Database Setup

### Step 1: Create Database and Table
Connect to MySQL and run the SQL script:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

Or manually execute in MySQL client:

```sql
-- Create the database
CREATE DATABASE IF NOT EXISTS cart_db;
USE cart_db;

-- Create cart_items table
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    image_url VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert sample data
INSERT INTO cart_items (name, sku, image_url, price, quantity) VALUES
('Wireless Headphones', 'SKU-1001', 'https://picsum.photos/80?1', 89.99, 1),
('Mechanical Keyboard', 'SKU-1002', 'https://picsum.photos/80?2', 129.50, 2),
('Ergonomic Mouse', 'SKU-1003', 'https://picsum.photos/80?3', 49.95, 1);
```

### Step 2: Update Database Configuration
Edit `src/main/resources/database.properties`:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/cart_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_mysql_password
db.pool.size=10
```

## Building the Application

```bash
mvn clean package
```

This creates: `target/cart-jsp.war`

## Deployment

### Option 1: Using Tomcat
1. Copy `target/cart-jsp.war` to `$CATALINA_HOME/webapps/`
2. Start Tomcat: `$CATALINA_HOME/bin/catalina.bat start`
3. Open browser: `http://localhost:8080/cart-jsp/`

### Option 2: Using Maven Tomcat Plugin
```bash
mvn tomcat7:deploy
```

## Access the Application

- **URL**: `http://localhost:8080/cart-jsp/`
- **Servlet Endpoint**: `http://localhost:8080/cart-jsp/cart`

## Features

- View all cart items from database
- Add items to cart
- Update item quantities
- Delete items from cart
- Automatic tax calculation (8%)
- Connection pooling with Commons DBCP2

## Troubleshooting

### Database Connection Error
- Verify MySQL is running
- Check credentials in `database.properties`
- Ensure `cart_db` database exists
- Verify JDBC driver is in classpath

### Class Not Found Error
- Run `mvn clean install` to download dependencies
- Check pom.xml for correct dependency versions

### Port Already in Use
- Change Tomcat port in `catalina.properties`
- Or use a different port: `http://localhost:8081/cart-jsp/`
