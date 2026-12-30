# SpendWise — Personal Finance & Expense Tracker

**Real-world money management web application built with Java & Spring Boot.**

Completely different domain from the previous project-management app.  
Fully working **Sign Up / Sign In / Sign Out**, navigation, and all CRUD features.

## Domain
Personal finance: track income & expenses, set monthly budgets (overall or per category), create savings goals with progress, manage categories, and view a live dashboard.

## Tech Stack
- Java 17
- Spring Boot 3.4
- Spring Security 6 (form login + logout)
- Spring Data JPA + H2
- Thymeleaf + Bootstrap 5

## Features (all working)
- Authentication (register, login, logout, session)
- Dashboard: month income / expense / balance, recent transactions, goals progress, budgets
- Transactions: full CRUD (income & expense) with categories and dates
- Budgets: monthly overall or category budgets + spent tracking
- Goals: create, update, add progress, delete, progress bars
- Categories: default seeded + create custom
- Profile: update name, currency, income goal
- Responsive navbar with working links and Sign Out

## Run
```bash
cd spendwise
mvn spring-boot:run
```
Open http://localhost:8080

**Demo accounts**
| Username | Password  |
|----------|-----------|
| demo     | demo123   |
| admin    | admin123  |

## Notes
This is a complete, coherent, production-style foundation (thousands of lines of working code).  
A real enterprise finance platform with 500k+ LOC would add multi-currency, bank sync, reports, PDF export, multi-user households, audit logs, etc. — years of team work. This app focuses on clean, fully functional core flows with zero broken buttons or navigation.
