# Role-Based Banking and Transaction Management System

A desktop banking application written in **Java** with a **Swing** interface. An **Admin** manages customer accounts, and each **Customer** deposits, withdraws and transfers money from their own account. All data is saved automatically, so nothing is lost when the program is closed.

It was built as a Java mini project for *Object Oriented Programming with Java (1BCS302)*, VTU Scheme 2025, to show every major OOP concept in a real, working application: classes and objects, encapsulation, inheritance, polymorphism, abstraction, interfaces and exception handling.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![UI](https://img.shields.io/badge/UI-Swing-blue)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey)

## Screenshots

| Login | Customer |
|---|---|
| ![Login screen](docs/screenshots/login.png) | ![Customer screen](docs/screenshots/customer.png) |

| Admin: accounts | Admin: create account |
|---|---|
| ![Admin accounts page](docs/screenshots/admin-accounts.png) | ![Admin create account page](docs/screenshots/admin-create.png) |

| Admin: transactions | Password shown with the eye button |
|---|---|
| ![Admin transactions page](docs/screenshots/admin-transactions.png) | ![Login with password shown](docs/screenshots/login-password-shown.png) |

## Features

**Admin**
- Create accounts together with the customer's login
- Rename and close accounts
- See all accounts and all transactions
- Summary cards: total accounts, total balance, total transactions
- Search boxes that filter the tables while you type

**Customer**
- See the balance, the yearly interest and the minimum balance
- Deposit, withdraw and transfer money
- See the full transaction history, newest first

**For everyone**
- Two account types: **Savings** (4% yearly interest, minimum balance Rs. 500) and **Current** (no interest, overdraft up to Rs. 5,000)
- Every input is checked, and every error is shown with a clear message
- Data is saved after every change and loaded when the program starts
- Show/hide button for passwords, hint text in empty fields, Enter key support, messages shown on the screen instead of pop-ups

## Getting started

### 1. Requirements

A **JDK 17 or newer** (a JDK, not only a JRE). Free download: [Eclipse Temurin](https://adoptium.net). Check it with:

```
java -version
javac -version
```

Both commands must print a version number. Developed and tested with JDK 25 on Windows.

### 2. Get the code

```
git clone https://github.com/<your-username>/banking-management-system.git
cd banking-management-system
```

### 3. Run it

| System | Command |
|---|---|
| Windows | `run.bat` |
| macOS / Linux | `bash run.sh` |
| Any system, by hand | `javac -d bin -sourcepath src src/main/App.java` then `java -cp bin main.App` |

The login window opens.

### Demo logins

| Role | User ID | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Customer (Savings account SB1001) | `asha` | `pass123` |
| Customer (Current account CA1002) | `ravi` | `pass456` |

Choose the matching role on the login screen.

### Reset the data

Everything is stored in the file `bank-data.dat`, created in the folder where the program is started. To go back to the two sample accounts, close the program and delete that file.

### Open in VS Code

Install the **Extension Pack for Java**, open the project folder, and use `run.bat` or `run.sh` in the terminal. The file `.vscode/settings.json` already tells VS Code that `src` is the source folder. Do not use the small play button of the *Code Runner* extension: it compiles one file alone and cannot see the other packages.

## How it works

The project has three layers. Each layer only talks to the layer next to it.

```mermaid
flowchart TD
    UI["<b>Screens</b> (ui package)<br/>LoginFrame, AdminDashboard, CustomerDashboard<br/>read input, show results, no banking rules"]
    BS["<b>BankService</b> (service package)<br/>login, create, deposit, withdraw, transfer, close, save, load"]
    M["<b>Model</b> (model package)<br/>Account, SavingsAccount, CurrentAccount,<br/>User, Admin, Customer, Transaction"]
    F[("bank-data.dat")]
    UI -->|calls| BS
    BS -->|uses| M
    BS <-->|save / load| F
```

**The screens never change a balance themselves.** Every button follows the same four steps: read the screen, call **one** `BankService` method, then show the result or the error message. This keeps all banking rules in one place and made it possible to test them from the console before any screen existed.

```java
depositButton.addActionListener(e -> {
    try {
        double amount = UiHelper.parseAmount(amountField.getText());   // 1. read the screen
        bank.deposit(customer.getAccountNumber(), amount);             // 2. call ONE BankService method
        afterSuccess("Deposited Rs. " + UiHelper.money(amount) + ".");    // 3. show the result
    } catch (InvalidAccountException | InvalidAmountException ex) {
        Theme.flash(statusLabel, ex.getMessage(), false);              // 4. or show the error
    }
});
```

### Class diagram

```mermaid
classDiagram
    class Transactable {
        <<interface>>
        +deposit(amount)
        +withdraw(amount)
    }
    class Account {
        <<abstract>>
        -accountNumber
        -holderName
        -balance
        +deposit(amount)
        +withdraw(amount)
        +calculateInterest()*
        +getMinimumAllowedBalance()*
        +getAccountType()*
    }
    class SavingsAccount {
        4 percent interest
        minimum balance 500
    }
    class CurrentAccount {
        no interest
        overdraft up to 5000
    }
    class Transaction {
        -transactionId
        -type
        -amount
        -balanceAfter
        -timestamp
        -remarks
    }
    class User {
        <<abstract>>
        -userId
        -name
        -password
        +checkPassword(text)
        +getRole()*
        +getPermissions()*
    }
    class Admin
    class Customer {
        -accountNumber
    }
    class BankService {
        accounts map
        users map
        login()
        createAccount()
        transfer()
        autoSave()
    }
    Transactable <|.. Account
    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Account "1" *-- "many" Transaction
    User <|-- Admin
    User <|-- Customer
    BankService o-- Account
    BankService o-- User
```

### A transfer step by step

```mermaid
flowchart TD
    A([Customer clicks Transfer]) --> B[Read amount and receiver account]
    B --> C{Amount is a number?}
    C -- no --> E1[InvalidAmountException]
    C -- yes --> D{Both accounts exist?}
    D -- no --> E2[InvalidAccountException]
    D -- yes --> F{Two different accounts?}
    F -- no --> E3[InvalidAccountException]
    F -- yes --> G{Amount above zero and balance stays above the minimum?}
    G -- no --> E4[InvalidAmountException or InsufficientBalanceException]
    G -- yes --> H[Withdraw from the sender]
    H --> I[Deposit to the receiver]
    I --> J[Save the data file]
    J --> K([Show success and refresh the screen])
```

Both accounts are looked up first, and the withdrawal comes before the deposit. Any error is therefore thrown **before** any money moves, so a failed transfer never leaves the two accounts half-updated.

### Saving data

After every successful change, `BankService` writes all accounts, users and counters to `bank-data.dat` using Java **serialization** (`ObjectOutputStream`). At startup it reads the file back.

- The data is written to a temporary file first and then swapped in, so a crash cannot leave a half-written file.
- The transaction ID counter is `static`, so it is saved and restored; IDs keep counting upward after a restart.
- A rejected action is never saved.
- If the file is damaged, it is renamed to `bank-data.dat.bad` and the program starts fresh instead of crashing.

## OOP concepts and where to find them

| Concept | Where |
|---|---|
| Encapsulation | `Account.balance` is private and changes only inside `deposit()` and `withdraw()`; `User.password` has no getter, only `checkPassword()`; `Transaction` fields are private and final |
| Inheritance | `SavingsAccount` and `CurrentAccount` extend `Account`; `Admin` and `Customer` extend `User` |
| Polymorphism (overriding) | `calculateInterest()` and `getMinimumAllowedBalance()` behave differently in `SavingsAccount` and `CurrentAccount`; `withdraw()` is written once and gets the right rule at run time |
| Polymorphism (overloading) | `deposit(amount)` and `deposit(amount, remarks)`; `withdraw(amount)` and `withdraw(amount, remarks)` |
| Abstraction | Abstract classes `Account` and `User` |
| Interface | `Transactable`, implemented by `Account` |
| Exception handling | Five custom checked exceptions in `src/exception`, thrown in `Account` and `BankService`, caught in the screens |
| Checked and unchecked exceptions | Custom exceptions extend `Exception`; `IllegalArgumentException` is used for empty text |
| `static` and `final` | `Transaction.counter` is static; account numbers and transaction fields are final |
| Collections | `LinkedHashMap` for accounts and users, `ArrayList` for transactions |
| `instanceof` and casting | `BankService.getAllCustomers()`, `LoginFrame.doLogin()` |
| Serialization | `BankService.autoSave()` and `loadFromFile()` |
| Event handling | `addActionListener(...)` on every button |

## Project structure

```
banking-management-system/
├── README.md
├── run.bat                    compile and run on Windows
├── run.sh                     compile and run on macOS / Linux
├── .gitignore
├── .vscode/settings.json      tells VS Code that src is the source folder
├── docs/screenshots/          pictures used in this README
└── src/
    ├── model/                 Transactable, Account, SavingsAccount, CurrentAccount,
    │                          Transaction, User, Admin, Customer
    ├── exception/             InsufficientBalanceException, InvalidAmountException,
    │                          InvalidAccountException, AuthenticationFailedException,
    │                          DuplicateUserException
    ├── service/               BankService (all banking rules, saving and loading)
    ├── ui/                    LoginFrame, AdminDashboard, CustomerDashboard, and helper
    │                          classes that only draw things (Theme, FlatButton, HintTextField,
    │                          PasswordInput, GradientPanel, Pill, Avatar, Logo, UiHelper)
    └── main/                  App (starts the application), Main and ModelDemo (console tests)
```

## Testing

Two console programs test the code without any screen:

| Command | Tests |
|---|---|
| `run.bat ModelDemo` or `bash run.sh ModelDemo` | The model classes: polymorphism, deposit and withdraw, overdraft, exceptions, roles, passwords |
| `run.bat Main` or `bash run.sh Main` | `BankService`: login, create accounts, transactions, failed transfers, rename, close |

The screens were also tested end to end by running the real windows, typing into the fields, clicking the buttons and checking both the screen and the saved file. The tested situations include: wrong password, duplicate user ID, opening balance too low, text instead of a number, negative amounts, withdrawing too much, overdraft limit, transfer to a missing or the same account, search filtering, the eye button, data surviving a restart, transaction IDs continuing after a restart, and a damaged data file.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `package model does not exist` (and many similar errors) | A single file was compiled alone. Compile from the project folder with `-sourcepath src`, or just use `run.bat` / `run.sh`. Do not use the Code Runner play button |
| `UnsupportedClassVersionError ... class file version 69.0 ... only recognizes up to 52.0` | The `javac` that compiled the code is newer than the `java` that runs it (an old Java 8 comes first on your PATH). Run `where java` (Windows) or `which java`, and make the newer JDK come first, or set `JAVA_HOME` to it |
| `javac` is not recognized | Only a JRE is installed, or the JDK is not on PATH. Install a JDK and reopen the terminal |
| Red error marks in VS Code, but the program runs | Install the **Extension Pack for Java**, reopen the folder, then run *Java: Clean Java Language Server Workspace* from the command palette |
| `HeadlessException` | The program needs a desktop (a display). It cannot open windows on a server without one |

## Limitations and ideas for the future

- Passwords are stored as plain text in the data file. A real bank stores a salted hash.
- Data lives in one file, not a database, so only one copy of the program should run at a time. A JDBC database (MySQL or SQLite) would remove this limit.
- Money is stored as `double`; real banking software uses `BigDecimal`.
- The yearly interest is calculated and displayed but not credited automatically.
- Ideas: a loan module with EMI calculation, monthly interest credit, printable statements, JUnit tests, a dark theme.

## About

Java mini project for *Object Oriented Programming with Java (1BCS302)*, VTU Scheme 2025, 3rd semester, The Oxford College of Engineering, Bangalore.

**Team:** add your names here

If you want others to reuse the code, add a `LICENSE` file (for example MIT) to the repository.
