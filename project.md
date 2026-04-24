# Lumière Restaurant — Project Documentation

## Summary
A fully functional web-based **Restaurant QR Order Automation System** built in Java.
Customers scan a table QR code → browse the menu → add to cart → place order → leave review.
Staff (Admin / Waiter / Kitchen) manage the entire workflow through dedicated dashboards.

## User Roles

| Role | Access |
|---|---|
| **ADMIN** | Full system access: dashboard, menu CRUD, table management, orders, reviews, reports |
| **WAITER** | Waiter panel: see table statuses, mark orders as served, handle ready notifications |
| **KITCHEN** | Kitchen Display System: view incoming orders, mark as preparing / ready |
| **CUSTOMER** | No login — access via QR session token embedded in table QR code |

## System Flow

```
Customer scans QR → Validates session token → Browses menu → Adds to cart
     → Places order → Order appears in KDS → Kitchen prepares → Marks READY
     → Waiter notified → Waiter serves → Customer leaves review
     → Admin sees review + revenue stats
```

## Architecture

**3-Tier MVC:**
```
UI Layer:       Spring MVC Controllers + Thymeleaf HTML templates
Business Layer: Service classes (OrderService, MenuService, etc.)
Data Layer:     DAO Interfaces → DAO Implementations → JPA Repositories → Supabase
```

**OOP Design:**
- `BaseEntity` abstract class → all entities inherit id, createdAt, updatedAt
- `StatusManageable<S>` interface → Order and RestaurantTable implement status transitions
- `Reportable` interface → Order implements revenue report generation
- `AbstractCrudService<T>` abstract class → all services inherit common CRUD
- DAO pattern: interface (`OrderDao`) + implementation (`OrderDaoImpl`) — services depend on interface

## Database Schema

### users
| Column | Type | Description |
|---|---|---|
| id | UUID PK | Auto-generated |
| name | VARCHAR(100) | Display name |
| email | VARCHAR(150) UNIQUE | Login email |
| password_hash | VARCHAR(255) | BCrypt hash |
| role | VARCHAR(20) | ADMIN / WAITER / KITCHEN |
| created_at | TIMESTAMPTZ | Auto |

### restaurant_tables
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| table_number | INT UNIQUE | Human-readable number |
| qr_code_url | VARCHAR(500) | Generated QR image URL |
| status | VARCHAR(20) | EMPTY / OCCUPIED / PREPARING / READY / PAYMENT |
| capacity | INT | Default 4 |

### categories
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| name | VARCHAR(100) | Category display name |
| image_url | VARCHAR(500) | Category icon/image |
| display_order | INT | Sorting order |
| is_active | BOOLEAN | Show/hide |

### menu_items
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| category_id | UUID FK → categories | |
| name | VARCHAR(200) | Item name |
| description | TEXT | Item description |
| price | DECIMAL(10,2) | Base price |
| image_url | VARCHAR(500) | Product photo |
| ingredients | TEXT | Comma-separated |
| allergens | TEXT | Allergen warnings |
| is_available | BOOLEAN | Toggle availability |

### qr_sessions
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| table_id | UUID FK → restaurant_tables | |
| session_token | VARCHAR(255) UNIQUE | URL-safe random token |
| customer_name | VARCHAR(100) | Optional |
| is_active | BOOLEAN | |
| expires_at | TIMESTAMPTZ | Session expiry |

### orders
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| table_id | UUID FK → restaurant_tables | |
| session_id | UUID FK → qr_sessions | |
| status | VARCHAR(20) | PENDING / PREPARING / READY / SERVED / CANCELLED |
| notes | TEXT | Customer notes |
| total_amount | DECIMAL(10,2) | Including VAT |
| created_at | TIMESTAMPTZ | |
| updated_at | TIMESTAMPTZ | |

### order_items
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| order_id | UUID FK → orders | |
| menu_item_id | UUID FK → menu_items | |
| quantity | INT | |
| unit_price | DECIMAL(10,2) | Snapshot at order time |
| notes | TEXT | Item-level notes |

### reviews
| Column | Type | Description |
|---|---|---|
| id | UUID PK | |
| order_id | UUID FK → orders | |
| table_id | UUID FK → restaurant_tables | |
| rating | INT (1–5) | Star rating |
| tags | TEXT[] | Taste, Service, Ambiance, Speed |
| review_text | TEXT | Written review |
| admin_response | TEXT | Admin reply |
| is_flagged | BOOLEAN | Reported |
| created_at | TIMESTAMPTZ | |

## Screen Inventory

| Screen | Template | Role |
|---|---|---|
| Login | `auth/login.html` | All |
| Admin Dashboard | `admin/dashboard.html` | ADMIN |
| Menu Management | `admin/menu.html` | ADMIN |
| Order Management | `admin/orders.html` | ADMIN |
| Table Management | `admin/tables.html` | ADMIN |
| Reviews Management | `admin/reviews.html` | ADMIN |
| Kitchen Display (KDS) | `staff/kitchen.html` | KITCHEN, ADMIN |
| Waiter Panel | `staff/waiter.html` | WAITER, ADMIN |
| Customer Menu | `customer/menu.html` | CUSTOMER (QR) |
| Product Detail | `customer/item-detail.html` | CUSTOMER (QR) |
| Cart / Checkout | `customer/cart.html` | CUSTOMER (QR) |
| Leave Review | `customer/review.html` | CUSTOMER (QR) |

## Phase Status

- [x] Phase 1: Project Foundation (Spring Boot setup, entities, DAOs, security, base layout)
- [ ] Phase 2: Admin Dashboard + Table Management
- [ ] Phase 3: Customer Ordering Flow (menu, cart, checkout)
- [ ] Phase 4: Admin Menu + Order Management
- [ ] Phase 5: Kitchen Display System + Waiter Panel
- [ ] Phase 6: Reviews, Reports & Final Polish

## Running the Project

```bash
# Prerequisites: Java 17+, Maven 3.8+
cd lumiere-restaurant
mvn spring-boot:run

# Access:
# http://localhost:8080/login         → Staff login
# http://localhost:8080/customer/menu?token=<QR_TOKEN>  → Customer menu
```

## Default Accounts (data.sql seed)
| Email | Password | Role |
|---|---|---|
| admin@lumiere.com | admin123 | ADMIN |
| kitchen@lumiere.com | kitchen123 | KITCHEN |
| waiter@lumiere.com | waiter123 | WAITER |
