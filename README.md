# Book Management System
A Java + Microsoft SQL Server (MSSQL) library book management 
system with CLI interface.

## Features
- Add and search books
- Borrow and return books
- Manage readers
- View overdue books
- Generate borrowing reports

## Tech Stack
- Java (JDBC)
- Microsoft SQL Server
- mssql-jdbc driver 13.2.1

## Requirements
- Java JDK 11 or higher
- Microsoft SQL Server
- [mssql-jdbc-13.2.1.jre11.jar](https://mvnrepository.com/artifact/com.microsoft.sqlserver/mssql-jdbc)

## Setup
### 1. Database
Run `BookManagementDB.sql` in SQL Server Management Studio.

### 2. Configuration
Copy the example config and fill in your credentials:
```
cp config.example.properties config.properties
```
Edit `config.properties` with your SQL Server host and credentials.

### 3. Compile
```
javac -cp mssql-jdbc-13.2.1.jre11.jar BookManagementSystem.java
```

### 4. Run
```
java -cp .;mssql-jdbc-13.2.1.jre11.jar BookManagementSystem
```

## Note
This project was built and tested on a local SQL Server instance.
`config.properties` is gitignored — never commit real credentials.
