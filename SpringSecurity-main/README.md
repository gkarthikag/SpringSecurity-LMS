# Spring Security Assignment: Library Management System

A simple Spring Boot + Spring Security app demonstrating in-memory authentication, role-based authorization, custom login, method-level security, and Thymeleaf UI.

## How to Run

**Prerequisites:** JDK 17+, Maven.

```bash
mvn spring-boot:run
```

Then open: `http://localhost:8080`

## Users & Roles (in-memory)

| Username   | Password    | Roles      |
|------------|-------------|------------|
| admin      | admin123    | ADMIN      |
| librarian  | lib123      | LIBRARIAN  |
| student    | student123  | STUDENT    |
| guest      | guest123    | GUEST      |

> Passwords are encoded with BCrypt at startup.

## Endpoints & Access Control

**Public (no auth):**
- `GET /` – Home
- `GET /about` – About
- `GET /login` – Custom login page
- `GET /books/public` – Public book catalog (JSON)

**Student (STUDENT):**
- `GET /books` – View all books
- `GET /books/{id}` – View book details
- `POST /books/{id}/reserve` – Reserve a book

**Librarian (LIBRARIAN) + Student perms:**
- `POST /books` – Add book (JSON body)
- `PUT /books/{id}` – Update book (JSON body)
- `GET /reservations` – View reservations
- `POST /reservations/{id}/approve?approve=true|false` – Approve/Reject

**Admin (ADMIN) + all previous perms:**
- `DELETE /books/{id}` – Delete book
- `GET /users` – Mock users page
- `GET /admin/reports` – Admin reports

## Security Configuration Highlights

- `@EnableMethodSecurity(prePostEnabled = true)` for method-level security
- In-memory users with `PasswordEncoder` (BCrypt)
- Role-based URL authorization via `SecurityFilterChain`
- Custom login, remember-me, logout success page
- Custom access denied page at `/access-denied`
- **CSRF disabled** for easy testing of POST/PUT/DELETE. Enable it for production and add CSRF tokens to forms/requests.

## Method-Level Security

Implemented in `BookService`:
- `@PreAuthorize` on `all()`, `addBook()`, `update()`, `delete()`, `reserve()`, `allReservations()`, `approve()`
- `@PostAuthorize` on `findById(Long id)` (example usage)

## Security Context Usage

`HomeController.home()` and `BookController.allBooks()` retrieve the authenticated username and display it in the header via Thymeleaf.

## Testing

Run:
```bash
mvn -q -Dtest='*Tests' test
```

Tests cover:
- Public endpoints accessible
- Role-based access denied for protected endpoints
- Login success & failure
- Example method-level security behavior
