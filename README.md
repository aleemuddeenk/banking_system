# Bank Account Manager

A Java web application that models Savings, Current and Fixed Deposit accounts. Each account type overrides the interest and withdrawal rules of a common abstract `Account` class. The app runs in the browser and uses only the JDK, with no external frameworks.

## Features

- Open Savings, Current and Fixed Deposit accounts
- Deposit and withdraw money, with each account type's rules applied
- Credit interest, and advance a Fixed Deposit by months
- Transaction log that marks each request as accepted or rejected, with the reason
- Rules table showing the overridden methods for each account type

## Account rules

| Account | Interest | Withdrawal |
|---|---|---|
| Savings | 4% per annum, credited monthly | Balance must stay at or above Rs. 500 |
| Current | None | Overdraft allowed down to -Rs. 10,000 |
| Fixed Deposit | 7% simple interest over the tenure, paid at maturity | Full closure only. After maturity: principal + interest. Before maturity: principal minus 1% penalty |

Fixed Deposits refuse deposits and interest credits.

## Project structure

```
Account.java                 abstract base class
SavingsAccount.java          overrides interest and withdrawal
CurrentAccount.java          overrides interest and withdrawal
FixedDeposit.java            overrides interest and withdrawal, with maturity and penalty
InsufficientFundsException.java
Bank.java                    holds accounts and the transaction log
Json.java                    JSON string escaping helper
WebServer.java               HTTP server and JSON API (JDK HttpServer)
Page.java                    HTML, CSS and JavaScript of the browser UI
```

## Requirements

- JDK 17 or later (check with `javac -version`)

## Run

```bash
javac -d out *.java
java -cp out WebServer
```

Then open **http://localhost:8080** in a browser.

To use a different port:

```bash
java -cp out WebServer 9090
```

Windows PowerShell works the same way, from the folder that contains the `.java` files.

## API

| Method | Endpoint | Parameters |
|---|---|---|
| GET | `/api/accounts` | none |
| GET | `/api/rules` | none |
| GET | `/api/log` | none |
| POST | `/api/create` | `type` (savings, current, fd), `holder`, `amount`, `tenure` |
| POST | `/api/deposit` | `id`, `amount` |
| POST | `/api/withdraw` | `id`, `amount` (ignored for Fixed Deposit) |
| POST | `/api/interest` | `id` |
| POST | `/api/advance` | `id`, `months` (Fixed Deposit only) |

## Notes

- Data is stored in memory. It resets when the server stops.
- Four sample accounts are created at start-up.
- Money values use `double`. A production system would use `BigDecimal`.

## Author

Aleemuddeen, CCE. Object Oriented Programming project.
