# ATM Project (Java + MySQL)

A simple command-line ATM application written in **Java** with **MySQL** as the backend database.  
It supports user authentication, checking balance, deposits, withdrawals, transfers, and viewing transaction history.

---

## Features
- **User Login** with User ID and PIN.
- **Check Balance** — View your current account balance.
- **Deposit** — Add funds to your account.
- **Withdraw** — Withdraw money from your account with balance checks.
- **Transfer** — Send money to another user.
- **Transaction History** — View recent transactions.

---

## Tech Stack
- **Java 17** (or later)
- **MySQL 8.x**
- **JDBC** (MySQL Connector/J)
- **VS Code** (with Java Extension Pack)

---

## Database Schema

**Database:** `atmdb`

**Tables:**
1. **users**
   - `user_id` (PK)
   - `name`
   - `pin_hash`
   - `failed_attempts`
2. **accounts**
   - `account_id` (PK)
   - `user_id` (FK → users.user_id)
   - `balance`
3. **transactions**
   - `transaction_id` (PK)
   - `account_id` (FK → accounts.account_id)
   - `type`
   - `amount`
   - `timestamp`

---

## Setup Instructions

### 1. Install Requirements
- Java 17+
- MySQL 8.x
- MySQL Workbench (optional but recommended)
- VS Code with Java Extension Pack

### 2. Create Database
Run the `create_db.sql` script in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS atmdb;
USE atmdb;

CREATE TABLE users (
  user_id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  pin_hash VARCHAR(255) NOT NULL,
  failed_attempts INT DEFAULT 0
);

CREATE TABLE accounts (
  account_id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT UNIQUE,
  balance DECIMAL(12,2) DEFAULT 0,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE transactions (
  transaction_id INT PRIMARY KEY AUTO_INCREMENT,
  account_id INT,
  type VARCHAR(20),
  amount DECIMAL(12,2),
  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

INSERT INTO users (name, pin_hash) VALUES ('John Doe','1234'), ('Jane Smith','5678');
INSERT INTO accounts (user_id, balance) VALUES (1, 5000.00), (2, 3000.00);
