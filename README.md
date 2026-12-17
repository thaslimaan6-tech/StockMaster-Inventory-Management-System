# 📦 StockMaster – Inventory Management System

**A JavaFX-based desktop application for managing products, suppliers, purchases, sales, and inventory using Java 21 and MySQL.**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue?logo=mysql)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)

## 📌 Overview

StockMaster is a desktop-based Inventory Management System developed using Java, JavaFX, JDBC, and MySQL.

The application provides a centralized platform for managing inventory operations, including product management, supplier management, purchase transactions, sales transactions, stock monitoring, and report generation.

It simplifies inventory management by maintaining organized records and automatically updating product quantities whenever purchases or sales are processed.

## ✨ Key Features

### 1. Product Management
- Add new products.
- View all available products.
- Update product information.
- Delete product records.
- Search for products.
- Maintain product prices and stock quantities.

### 2. Supplier Management
- Add supplier details.
- View supplier records.
- Update supplier information.
- Delete supplier records.
- Search suppliers.

### 3. Purchase Management
- Record product purchases.
- Maintain supplier and purchase details.
- Store individual purchase items.
- Automatically increase stock after successful purchases.

### 4. Sales Management
- Record sales transactions.
- Maintain sales history.
- Calculate total sale amounts.
- Validate available stock before processing sales.
- Automatically decrease stock after successful sales.
- Reject transactions when stock is insufficient.

### 5. Stock Management
- View available inventory.
- Monitor product quantities.
- Identify low-stock products.
- Identify out-of-stock products.
- Calculate inventory value.

### 6. Reports
- Sales reports with date filtering.
- Purchase reports with supplier details.
- Inventory reports with stock status and inventory value.
- Sales and purchase summaries.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core programming language |
| JavaFX | Desktop user interface |
| MySQL | Relational database |
| JDBC | Database connectivity |
| MySQL Connector/J | MySQL JDBC driver |
| Apache Maven | Build and dependency management |
| Visual Studio Code | Development environment |

## 🏗️ Project Architecture

StockMaster follows a layered architecture:

```text
          USER
            |
            v
     PRESENTATION LAYER
          JavaFX
            |
            v
      APPLICATION LAYER
        Java Classes
            |
            v
      DATA ACCESS LAYER
          DAO Classes
            |
            v
       JDBC CONNECTIVITY
            |
            v
       DATABASE LAYER
           MySQL
```

## 📂 Project Structure

```text
StockMaster/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── stockmaster/
│       │           │
│       │           ├── Main.java
│       │           │
│       │           ├── database/
│       │           │   └── DBConnection.java
│       │           │
│       │           ├── dao/
│       │           │   ├── ProductDAO.java
│       │           │   ├── ProductCRUDTest.java
│       │           │   ├── ProductTest.java
│       │           │   ├── SupplierDAO.java
│       │           │   ├── SupplierCRUDTest.java
│       │           │   ├── PurchaseDAO.java
│       │           │   ├── PurchaseCRUDTest.java
│       │           │   ├── SaleDAO.java
│       │           │   ├── SaleCRUDTest.java
│       │           │   ├── StockManagementDAO.java
│       │           │   └── ReportDAO.java
│       │           │
│       │           ├── model/
│       │           │   ├── Product.java
│       │           │   ├── Supplier.java
│       │           │   ├── Purchase.java
│       │           │   ├── PurchaseItem.java
│       │           │   ├── Sale.java
│       │           │   └── SaleItem.java
│       │           │
│       │           └── view/
│       │               ├── ProductView.java
│       │               ├── SupplierView.java
│       │               ├── PurchaseView.java
│       │               ├── SaleView.java
│       │               ├── StockManagementView.java
│       │               └── ReportView.java
│       │
│       └── resources/
│
├── pom.xml
├── .gitignore
└── README.md
```

## 🗄️ Database Design

The application uses a MySQL database named:

`stockmaster_db`

The database contains the following tables:

| Table | Description |
|---|---|
| `admin` | Administrator records |
| `products` | Product details and stock quantities |
| `suppliers` | Supplier information |
| `purchases` | Purchase transaction records |
| `purchase_items` | Individual purchase details |
| `sales` | Sales transaction records |
| `sale_items` | Individual sale details |

Purchase and sales transactions are connected to their respective item records and product records.

## ⚙️ Installation and Setup

### Prerequisites

Install the following:

- JDK 21
- Apache Maven
- MySQL Server
- MySQL Workbench
- Visual Studio Code or another Java IDE

### Step 1: Clone the Repository

```bash
git clone https://github.com/thaslimaan6-tech/StockMaster-Inventory-Management-System.git
```

### Step 2: Navigate to the Project

```bash
cd StockMaster-Inventory-Management-System
```

### Step 3: Create the Database

Open MySQL Workbench and execute:

```sql
CREATE DATABASE stockmaster_db;
```

Create the seven tables listed in the Database Design section using the SQL schema required by the application.

### Step 4: Configure Database Credentials

The application reads MySQL credentials through environment variables.

In Windows PowerShell:

```powershell
$env:STOCKMASTER_DB_USER = "root"

$secure = Read-Host "Enter MySQL password" -AsSecureString

$env:STOCKMASTER_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
```

**Security Note:** Never upload your database password or private credentials to GitHub.

### Step 5: Build the Project

```bash
mvn clean install
```

### Step 6: Run the Application

```bash
mvn exec:java "-Dexec.mainClass=com.stockmaster.Main"
```

The StockMaster desktop application should launch after a successful database connection.

## 🔄 Application Workflow

```text
      PRODUCT MANAGEMENT
              |
              v
      SUPPLIER MANAGEMENT
              |
              v
      PURCHASE MANAGEMENT
              |
              v
     AUTOMATIC STOCK INCREASE
              |
              v
       SALES MANAGEMENT
              |
              v
     AUTOMATIC STOCK DEDUCTION
              |
              v
       STOCK MONITORING
              |
              v
       REPORTS & ANALYTICS
```

## 🧪 Testing

The project includes CRUD test programs and database validation logic for:

- Product operations.
- Supplier operations.
- Purchase transactions.
- Automatic stock increases.
- Sales transactions.
- Automatic stock deductions.
- Insufficient stock validation.
- Transaction rollback.
- Purchase and sales history.

## 🚀 Future Enhancements

- Secure administrator authentication.
- Employee and role-based access.
- Barcode scanning integration.
- Automated low-stock notifications.
- Advanced sales analytics.
- Database backup and recovery.
- Cloud-based inventory management.

## 🎯 Learning Outcomes

Developing StockMaster provided practical experience in:

- Object-Oriented Programming using Java.
- Desktop application development using JavaFX.
- Database design and management using MySQL.
- JDBC connectivity.
- CRUD operations using DAO classes.
- Database transaction management.
- Exception handling and debugging.
- Maven dependency management.
- Git and GitHub version control.

## 👩‍💻 Developer
**Shaik Asliman Thaslimaan**

**Project Name:** StockMaster – Inventory Management System

**GitHub:** [StockMaster Repository](https://github.com/thaslimaan6-tech/StockMaster-Inventory-Management-System)
