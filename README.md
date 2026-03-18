# SplitwiseApp

A desktop application to manage expenses and bills with friends, built with Java, Swing, and MySQL.

## Features

- User registration and login
- Create and manage groups
- Add members to groups
- Add expenses with equal splits
- View balances and settle up
- Track payment history

## Prerequisites

- Java 8 or higher
- MySQL 5.7 or higher
- Maven

## Setup

### Database Setup

1. Create a MySQL database using the provided SQL script:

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
│       └── config.properties
└── target/ 
```

**Note:**
- All logic is now consolidated into a single file per section (model, dao, service, util, ui).
- You only need to include these files in your project report for clarity and brevity.
- All other files (old models, DAOs, services, and UI panels) have been removed for a clean structure.

