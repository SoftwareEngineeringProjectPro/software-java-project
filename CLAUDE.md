# CLAUDE.md — Lumière Restaurant QR Order Automation System

## Project Overview
A web-based restaurant QR ordering system built with Java Spring Boot + Thymeleaf,
connected to Supabase (PostgreSQL). Customers scan a QR code to browse the menu and
place orders. Staff manage tables, kitchen workflow, and reviews via role dashboards.

## Tech Stack
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.x
- **Templating**: Thymeleaf + Thymeleaf Extras Security
- **Database**: Supabase (PostgreSQL) via Spring Data JPA
- **Build Tool**: Maven
- **Security**: Spring Security 6.x
- **Frontend**: Tailwind CSS (CDN), Material Symbols, vanilla JS
- **QR Codes**: ZXing library
- **UI Design**: Lumière design system

## Architecture — 3-Tier MVC
```
UI LAYER       → Controllers + Thymeleaf Templates
BUSINESS LAYER → Services + DTOs
DATA LAYER     → DAO interfaces → DAO impls → JPA Repositories → Supabase
```

## Package Structure
- `com.lumiere.restaurant` — root
- `config/` — SecurityConfig, WebMvcConfig
- `controller/admin/` — Admin-facing controllers
- `controller/staff/` — Kitchen and waiter controllers
- `controller/customer/` — Customer-facing controllers (QR session)
- `controller/api/` — AJAX/REST endpoints
- `domain/entity/` — JPA entities (all extend BaseEntity)
- `domain/enums/` — UserRole, TableStatus, OrderStatus
- `domain/interfaces/` — Reportable, StatusManageable
- `domain/dao/` — DAO interfaces
- `domain/dao/impl/` — DAO implementations
- `domain/repository/` — Spring Data JPA repositories
- `service/` — Business logic services
- `dto/` — Data Transfer Objects

## OOP Principles Used
- **Inheritance**: All entities extend `BaseEntity`; services extend `AbstractCrudService`
- **Interfaces**: `Reportable`, `StatusManageable<S>` implemented by Order, RestaurantTable
- **DAO Pattern**: Interface + Implementation separating data access from business logic
- **Dependency Injection**: Services inject DAO interfaces (not repositories directly)
- **Encapsulation**: Business rules enforced inside service methods
- **Polymorphism**: Generic abstract service handles common CRUD for all entity types

## Code Standards
- All business logic in Service classes — Controllers are thin (receive, delegate, return view)
- `@Transactional` on all write operations in services
- Bean Validation (`@NotNull`, `@Size`, `@Email`) on DTO fields
- `BindingResult` checked in controllers, errors forwarded to template
- No credentials in source code — use `application-dev.properties` (git-ignored)

## Git Workflow
- **Branch**: `develop` (never commit directly to `main` or `master`)
- **Commit style**: Conventional Commits — `feat:`, `fix:`, `docs:`, `refactor:`, `test:`
- **GitHub**: https://github.com/softwareengineeringproject-fake/software-java-project--fake-

## Design System — Lumière
- **Colors**: Primary `#715b3e`, Gold `#C9A84C`→`#A07830`, Background `#fbf9f4`
- **Fonts**: Playfair Display (headings), Inter (body) — via Google Fonts CDN
- **Icons**: Material Symbols Outlined
- **CSS Framework**: Tailwind CSS via CDN

## Environment Setup
1. Copy `application.properties` and fill in your Supabase credentials
2. Run `mvn spring-boot:run`
3. Navigate to `http://localhost:8080/login`
4. Default admin: `admin@lumiere.com` / `admin123`

## Supabase Config (application-dev.properties — git ignored)
```properties
spring.datasource.url=jdbc:postgresql://<HOST>:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=<PASSWORD>
```
