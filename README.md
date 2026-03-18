# SplitwiseApp

A desktop application to manage expenses and bills with friends, built with Java, Swing, and MySQL.

## What this project is

This is a **Splitwise-like desktop app** where you can:
- register/login
- create groups and add members
- add expenses and split them
- view balances and record payments (“settle up”)

## Tech stack

- **Java + Swing** UI
- **MySQL** database
- **Maven** build/run (`exec-maven-plugin`)

## Features

- User registration and login
- Create and manage groups
- Add members to groups
- Add expenses with equal splits
- View balances and settle up
- Track payment history

## Prerequisites

- **Java**: 8+ (works on newer JDKs too)
- **MySQL**: 5.7+
- **Maven**: 3.x

## Quickstart (copy/paste)

1. Create the database schema (see **Database Setup** below)
2. Configure DB credentials using **Option A** (recommended) or **Option B**
3. Run:

```bash
mvn clean compile exec:java -Dexec.mainClass="com.splitwise.ui.MainApp"
```

## Setup

### Database Setup

Create a MySQL database + tables (run once).

```sql
CREATE DATABASE IF NOT EXISTS splitwise_app
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE splitwise_app;

CREATE TABLE users (
  user_id    INT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL UNIQUE,
  password   VARCHAR(60)  NOT NULL,
  created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_groups (
  group_id    INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  created_by  INT         NOT NULL,
  created_at  TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (created_by) REFERENCES users(user_id)
);

CREATE TABLE group_members (
  group_id  INT       NOT NULL,
  user_id   INT       NOT NULL,
  joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (group_id, user_id),
  FOREIGN KEY (group_id) REFERENCES user_groups(group_id),
  FOREIGN KEY (user_id)  REFERENCES users(user_id)
);

CREATE TABLE expenses (
  exp_id      INT AUTO_INCREMENT PRIMARY KEY,
  group_id    INT       NOT NULL,
  paid_by     INT       NOT NULL,
  amount      DECIMAL(10,2) NOT NULL,
  description VARCHAR(255),
  exp_date    DATE      NOT NULL,
  created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (group_id) REFERENCES user_groups(group_id),
  FOREIGN KEY (paid_by)  REFERENCES users(user_id),
  INDEX idx_exp_group   (group_id),
  INDEX idx_exp_paid_by (paid_by)
);

CREATE TABLE shares (
  exp_id    INT          NOT NULL,
  user_id   INT          NOT NULL,
  share_amt DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (exp_id, user_id),
  FOREIGN KEY (exp_id)  REFERENCES expenses(exp_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  INDEX idx_share_user   (user_id)
);

CREATE TABLE payments (
  pay_id     INT AUTO_INCREMENT PRIMARY KEY,
  from_user  INT          NOT NULL,
  to_user    INT          NOT NULL,
  amount     DECIMAL(10,2) NOT NULL,
  pay_date   DATE         NOT NULL,
  created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (from_user) REFERENCES users(user_id),
  FOREIGN KEY (to_user)   REFERENCES users(user_id),
  INDEX idx_pay_from_to  (from_user, to_user)
);
```

### Configuration

Choose ONE option.

#### Option A: Environment variables (recommended for public repos)

Set these in your shell (don’t commit them):

- `SPLITWISE_DB_URL` (example: `jdbc:mysql://localhost:3306/splitwise_app?useSSL=false&serverTimezone=UTC`)
- `SPLITWISE_DB_USER`
- `SPLITWISE_DB_PASSWORD`

**Windows PowerShell example:**

```powershell
$env:SPLITWISE_DB_URL = "jdbc:mysql://localhost:3306/splitwise_app?useSSL=false&serverTimezone=UTC"
$env:SPLITWISE_DB_USER = "root"
$env:SPLITWISE_DB_PASSWORD = "your_password"
```

**macOS/Linux example:**

```bash
export SPLITWISE_DB_URL="jdbc:mysql://localhost:3306/splitwise_app?useSSL=false&serverTimezone=UTC"
export SPLITWISE_DB_USER="root"
export SPLITWISE_DB_PASSWORD="your_password"
```

#### Option B: Local config file

1. Copy `src/main/resources/config.properties.example` to `src/main/resources/config.properties`
2. Edit `src/main/resources/config.properties` to set your database connection details.

`config.properties` is intentionally ignored by git to avoid leaking credentials.

### Build

```bash
mvn clean compile
```

### Run

```bash
mvn exec:java -Dexec.mainClass="com.splitwise.ui.MainApp"
```

## Usage

1. **Register a new account or login** with an existing account.
2. **Create a group** from the Groups tab.
3. **Add members** to your group.
4. **Add expenses** from the Expenses tab by selecting a group, entering the expense details, and specifying how to split the cost.
5. **View balances** and settle up from the Settle Up tab.

## Troubleshooting

- **App opens but login/register fails**
  - Ensure **MySQL server is running**
  - Ensure the **`splitwise_app` schema + tables exist** (Database Setup)
  - Verify credentials (Option A/Option B)

- **`Access denied for user ...`**
  - Your MySQL username/password is wrong, or the user doesn’t have permission on `splitwise_app`.

- **`Communications link failure` / can’t connect**
  - MySQL isn’t running, port differs from `3306`, or URL is wrong.

## Security note (important)

- Never commit real credentials.
- This repo ignores `src/main/resources/config.properties`. Use env vars or create the file locally from `config.properties.example`.

## Project Structure (Minimal, Report-Ready)

```
SplitwiseApp/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/splitwise/
│   │   │   ├── model/DataModels.java
│   │   │   ├── dao/DataAccess.java
│   │   │   ├── service/AppServices.java
│   │   │   ├── util/DBUtil.java
│   │   │   ├── ui/MainApp.java
│   │   │   └── ui/Panels.java
│   └── resources/
│       ├── config.properties.example
│       └── config.properties              # local only (ignored by git)
└── target/ 
```

**Note:**
- All logic is now consolidated into a single file per section (model, dao, service, util, ui).
- You only need to include these files in your project report for clarity and brevity.
- All other files (old models, DAOs, services, and UI panels) have been removed for a clean structure.

