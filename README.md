
# MedSync – Hospital Pharmacy Management System

MedSync is a Java-based Hospital Pharmacy Management System developed to simplify and manage pharmacy operations. It provides features for medicine inventory, stock management, patient records, prescriptions, billing, supplier management and sales reports.

## Technologies Used

- Java 17
- MySQL
- JDBC
- VS Code
- Git and GitHub

## Features

### 1. Medicine Management
- Add, search, view and delete medicines.
- Manage medicine details such as price, type and minimum stock.
- Identify medicines that require prescriptions.

### 2. Inventory and Batch Management
- Add and manage medicine batches.
- Track batch quantities and expiry dates.
- Dispense stock using FEFO (First Expiry, First Out).
- View low-stock, expired and expiring medicines.

### 3. Patient Management
- Register and manage patient details.
- View patient records.

### 4. Prescription Management
- Create prescriptions for registered patients.
- Add prescribed medicines and quantities.
- Validate prescription status and expiry.
- Track dispensed quantities.
- Prevent dispensing beyond the prescribed quantity.

### 5. Dispensing and Billing
- Add medicines to the billing cart.
- Generate bills with 12% GST.
- Save sales and sale-item records in MySQL.
- Deduct stock using FEFO.
- Perform stock deduction, prescription updates and sale creation in a single database transaction.

### 6. Supplier Management
- Maintain supplier records.

### 7. Purchase Order Management
- Create and manage purchase orders.
- Maintain purchase order items and amounts.

### 8. Sales and Revenue Reports
- View sales history and sale details.
- Generate revenue-related reports.

### 9. CSV Import and Export
- Import and export supported pharmacy data using CSV files.

## Project Structure

```text
MedSync/
├── src/
│   ├── comparators/
│   ├── dao/
│   ├── database/
│   ├── enums/
│   ├── exceptions/
│   ├── interfaces/
│   ├── io/
│   ├── model/
│   ├── service/
│   ├── ui/
│   └── util/
├── lib/
├── bin/
└── README.md
```

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Create a database named:

```sql
CREATE DATABASE medsync_db;
```

3. Create the required tables using the project database schema.
4. Configure the database connection using these environment variables:

```text
MEDSYNC_DB_URL
MEDSYNC_DB_USER
MEDSYNC_DB_PASSWORD
```

Example URL:

```text
jdbc:mysql://localhost:3306/medsync_db
```

Do not upload database passwords or other credentials to GitHub.

## Running the Project

1. Install JDK 17 or later.
2. Open the project folder in Visual Studio Code.
3. Install the Extension Pack for Java.
4. Add the MySQL Connector/J library to the project dependencies.
5. Configure the database environment variables.
6. Open `src/ui/Main.java`.
7. Run the Java application.

## Important Implementation Details

- JDBC is used for database connectivity.
- DAO classes handle database operations.
- Service classes contain application logic.
- FEFO ensures that batches with earlier expiry dates are dispensed first.
- Database transactions help maintain consistency during checkout.
- Custom exceptions are used for handling application errors.

## Future Enhancements

- Complete integration of additional pharmacy workflows.
- Improved dashboard and graphical reporting.
- Enhanced user authentication and role-based access.
- Additional database-backed analytics.

## Developer

Developed as an academic project using Java and MySQL.
