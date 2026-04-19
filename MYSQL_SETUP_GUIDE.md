# MySQL Database Setup Guide for Vehicle Rental System

## 📋 Prerequisites

Before running the application with MySQL, ensure you have:

1. **MySQL Server** installed (version 8.0 or higher recommended)
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Or install via package manager:
     ```bash
     # macOS (using Homebrew)
     brew install mysql
     
     # Ubuntu/Debian
     sudo apt-get install mysql-server
     
     # Windows - Download installer from MySQL website
     ```

2. **MySQL Server Running**
   ```bash
   # macOS
   brew services start mysql
   
   # Linux
   sudo systemctl start mysql
   
   # Windows - MySQL should start automatically as a service
   ```

---

## 🗄️ Database Setup

### Step 1: Create the Database

Connect to MySQL as root:
```bash
mysql -u root -p
```

Create the database:
```sql
CREATE DATABASE vehicle_rental_system;
```

Verify the database was created:
```sql
SHOW DATABASES;
```

Exit MySQL:
```sql
EXIT;
```

### Step 2: Create MySQL User (Optional but Recommended)

For better security, create a dedicated user for the application:

```bash
mysql -u root -p
```

```sql
-- Create a new user
CREATE USER 'vrs_user'@'localhost' IDENTIFIED BY 'your_secure_password';

-- Grant privileges on the database
GRANT ALL PRIVILEGES ON vehicle_rental_system.* TO 'vrs_user'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- Exit
EXIT;
```

---

## ⚙️ Configure the Application

### Update Database Configuration

Edit the file: `src/main/resources/database.properties`

```properties
# MySQL Database Configuration
db.host=localhost
db.port=3306
db.name=vehicle_rental_system
db.username=root
db.password=your_mysql_password

# Connection settings
db.useSSL=false
db.serverTimezone=UTC
db.autoReconnect=true
db.useUnicode=true
db.characterEncoding=UTF-8
```

Note: If you run the application using `./run.sh` (the provided startup script) instead of via Maven, the script expects any JDBC driver jars to be present in the top-level `lib/` folder. If you plan to use MySQL, download the MySQL Connector/J jar and place it in `lib/` (for example `lib/mysql-connector-j-8.0.33.jar`). If you run the app with Maven (for example `mvn exec:java` or building a jar-with-dependencies), Maven will fetch the connector automatically.

**Important Configuration Notes:**

1. **db.username**: Change to your MySQL username (default: `root` or the user you created)
2. **db.password**: Change to your MySQL password
3. **db.name**: The database name (default: `vehicle_rental_system`)
4. **db.host**: Use `localhost` for local development
5. **db.port**: Default MySQL port is `3306`

### Alternative: Use Custom User

If you created a dedicated user (recommended):

```properties
db.username=vrs_user
db.password=your_secure_password
```

---

## 🏗️ Database Schema

The application will automatically create the following tables on first run:

### Tables Created:

1. **users** - User accounts with authentication and security questions
2. **admins** - Administrator accounts
3. **vehicles** - Vehicle inventory with detailed information
4. **bookings** - Rental bookings with status tracking

### Default Data:

- **Default Admin Account:**
  - Username: `admin`
  - Password: `admin123`
  - Email: `admin@vrs.com`

- **Sample Vehicles:** 5 pre-loaded vehicles for testing

---

## 🚀 Build and Run

### 1. Clean and Compile

```bash
mvn clean compile
```

### 2. Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.vrs.VehicleRentalSystemApp"
```

Or use the provided scripts:

```bash
# Compile
./compile.sh

# Run
./run.sh
```

---

## 🔍 Verify MySQL Connection

### Check if MySQL is Running:

```bash
# macOS/Linux
mysql -u root -p -e "SELECT VERSION();"

# Or check the service status
# macOS
brew services list | grep mysql

# Linux
sudo systemctl status mysql
```

### Test Database Connection:

```bash
mysql -u root -p vehicle_rental_system
```

```sql
-- Show tables created by the application
SHOW TABLES;

-- Check sample data
SELECT * FROM vehicles;
SELECT * FROM admins;
```

---

## 🛠️ Troubleshooting

### Issue: "Access denied for user"

**Solution:**
1. Verify your MySQL username and password in `database.properties`
2. Reset MySQL root password if forgotten:
   ```bash
   # macOS
   mysql.server stop
   mysqld_safe --skip-grant-tables &
   mysql -u root
   ```
   ```sql
   USE mysql;
   UPDATE user SET authentication_string=PASSWORD('new_password') WHERE User='root';
   FLUSH PRIVILEGES;
   EXIT;
   ```

### Issue: "Unknown database 'vehicle_rental_system'"

**Solution:**
Create the database manually:
```bash
mysql -u root -p -e "CREATE DATABASE vehicle_rental_system;"
```

### Issue: "Communications link failure"

**Solution:**
1. Ensure MySQL server is running
2. Check the port number (default: 3306)
3. Verify firewall settings
4. Update `db.host` to `127.0.0.1` instead of `localhost`

### Issue: "The server time zone value is unrecognized"

**Solution:**
Already configured in `database.properties`:
```properties
db.serverTimezone=UTC
```

### Issue: "Driver not found"

**Solution:**
Rebuild the project to download MySQL Connector:
```bash
mvn clean install
```

---

## 📊 Database Management Tools

### Recommended Tools for MySQL Management:

1. **MySQL Workbench** (Official GUI)
   - Download: https://dev.mysql.com/downloads/workbench/

2. **phpMyAdmin** (Web-based)
   - Install via XAMPP, MAMP, or standalone

3. **DBeaver** (Universal Database Tool)
   - Download: https://dbeaver.io/

4. **Command Line**
   ```bash
   mysql -u root -p vehicle_rental_system
   ```

---

## 🔐 Security Best Practices

1. **Never commit credentials** to version control
   - Add `database.properties` to `.gitignore`

2. **Use strong passwords** for MySQL users

3. **Create dedicated database users** instead of using root

4. **Restrict user privileges** to only required operations

5. **Use SSL connections** in production:
   ```properties
   db.useSSL=true
   ```

---

## 🔄 Migration from SQLite

If you're migrating from SQLite, note the changes:

### Syntax Changes:
- `INTEGER PRIMARY KEY AUTOINCREMENT` → `INT AUTO_INCREMENT PRIMARY KEY`
- `TEXT` → `VARCHAR(n)` or `TEXT`
- `REAL` → `DECIMAL(10,2)` for currency
- `BOOLEAN DEFAULT 1` → `BOOLEAN DEFAULT TRUE`
- `INSERT OR IGNORE` → `INSERT IGNORE`
- `last_insert_rowid()` → `LAST_INSERT_ID()`

### Features Added:
- **InnoDB Engine** for ACID compliance
- **Foreign Key Constraints** with CASCADE
- **Indexes** for better query performance
- **UTF-8MB4** character set for emoji and special characters

---

## 📞 Support

For issues or questions:

1. Check MySQL error logs:
   ```bash
   # macOS
   tail -f /usr/local/var/mysql/*.err
   
   # Linux
   sudo tail -f /var/log/mysql/error.log
   ```

2. Enable application debug logging in `DatabaseConnection.java`

3. Verify MySQL version compatibility:
   ```bash
   mysql --version
   ```

---

## ✅ Success Checklist

- [ ] MySQL Server installed and running
- [ ] Database `vehicle_rental_system` created
- [ ] User credentials configured in `database.properties`
- [ ] Maven dependencies downloaded (`mvn clean install`)
- [ ] Application starts without errors
- [ ] Can login with admin credentials (admin/admin123)
- [ ] Sample vehicles are displayed

---

**Last Updated:** November 10, 2025
**MySQL Version:** 8.0.33 (Compatible with 5.7+)
**Java Version:** 17+
