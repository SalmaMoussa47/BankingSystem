# SecureBank - Java Banking System

A comprehensive banking system built with JavaFX featuring a modern, professional GUI.

## Features

### Customer Features

- **Account Management**: Create and manage Savings, Checking, and Current accounts
- **Transactions**: Deposit, withdraw, and transfer funds
- **Beneficiary Management**: Add, edit, and manage beneficiaries for quick transfers
- **Loan Services**: Apply for loans, EMI calculator, loan repayment tracking
- **Card Management**: Virtual debit/credit cards with PIN management
- **Notifications**: Real-time alerts for transactions and account activities
- **Settings**: Profile management, security settings, preferences

### Admin Features

- **Dashboard**: Overview of system statistics
- **User Management**: View and manage all users
- **Loan Approvals**: Approve or reject loan applications

## Tech Stack

- **Language**: Java 17+
- **GUI Framework**: JavaFX 21
- **Database**: SQLite
- **Build Tool**: Maven
- **Password Hashing**: BCrypt

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## How to Run

### Option 1: Using Maven (Recommended)

1. **Install Maven** if not already installed

   - Download from: https://maven.apache.org/download.cgi
   - Or use: `choco install maven` (Windows with Chocolatey)

2. **Navigate to project directory**

   ```bash
   cd BankingSystem
   ```

3. **Build and run**
   ```bash
   mvn clean javafx:run
   ```

### Option 2: Using IDE (Easiest)

1. **Open in IntelliJ IDEA, Eclipse, or VS Code**
2. **Import as Maven project**
3. **Let IDE download dependencies** automatically
4. **Run Main.java** as Java Application

### Option 3: Manual Setup

1. Download required JARs and add to classpath
2. Run with JavaFX modules:
   ```bash
   java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp "lib/*" com.bankingsystem.Main
   ```

## Default Login Credentials

| Role  | Username | Password |
| ----- | -------- | -------- |
| Admin | admin    | admin123 |

_New users can register through the Sign Up form._

## Project Structure

```
BankingSystem/
├── src/main/java/com/bankingsystem/
│   ├── Main.java                 # Application entry point
│   ├── config/                   # Database configuration
│   ├── model/                    # Entity classes
│   ├── dao/                      # Data Access Objects
│   ├── service/                  # Business logic
│   ├── controller/               # UI Controllers
│   └── view/                     # View management
├── src/main/resources/
│   └── css/                      # Stylesheets
└── pom.xml                       # Maven configuration
```

## Screenshots

The application features:

- Modern gradient login screen
- Clean dashboard with summary cards
- Professional card visuals for debit/credit cards
- Intuitive navigation sidebar
- Responsive tables and forms

## License

This project is for educational purposes.
