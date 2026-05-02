# Courier Management System — Spring Boot

Converted from a console-based Java application to a full Spring Boot REST API.
All original business logic is preserved without modification.

---

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Framework   | Spring Boot 3.2.5                 |
| Language    | Java 17                           |
| Database    | H2 (file-based, replaces .txt files) |
| ORM         | Spring Data JPA / Hibernate       |
| Build       | Maven                             |

---

## How to Run

```bash
cd courier-management
mvn spring-boot:run
```

The app starts on **http://localhost:8080**

H2 Console: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:file:./courierdb`
- Username: `sa`
- Password: *(leave blank)*

---

## Default Credentials

| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | admin123 |

---

## API Endpoints

### Auth (No token required)

| Method | URL                             | Body                                                    | Description              |
|--------|---------------------------------|---------------------------------------------------------|--------------------------|
| POST   | /api/auth/admin/login           | `{"username":"admin","password":"admin123"}`            | Admin login → token      |
| POST   | /api/auth/employee/login        | `{"username":"emp1","password":"pass"}`                 | Employee login → token   |
| POST   | /api/auth/customer/login        | `{"username":"cust1","password":"pass"}`                | Customer login → token   |
| POST   | /api/auth/customer/register     | `{"username":"u","password":"p","name":"n","address":"a","phone":1234567890}` | Register customer |
| POST   | /api/auth/logout                | *(header only)*                                         | Logout / invalidate token |

### Tracking (No token required)

| Method | URL                  | Description                        |
|--------|----------------------|------------------------------------|
| GET    | /api/track/{id}      | Track a courier by tracking ID     |

### Admin (Requires X-Auth-Token from admin login)

| Method | URL                    | Body                                                                           | Description          |
|--------|------------------------|--------------------------------------------------------------------------------|----------------------|
| POST   | /api/admin/employees   | `{"name":"John","address":"Addr","phone":9876543210,"pincode":682001,"username":"emp1","password":"pass"}` | Add employee |
| GET    | /api/admin/employees   | —                                                                              | View all employees   |
| GET    | /api/admin/couriers    | —                                                                              | View all couriers    |

### Employee (Requires X-Auth-Token from employee login)

| Method | URL                                        | Body                      | Description                    |
|--------|--------------------------------------------|---------------------------|--------------------------------|
| GET    | /api/employee/deliveries                   | —                         | View assigned deliveries       |
| PUT    | /api/employee/couriers/{trackingId}/status | `{"status":"Delivered"}`  | Update courier status          |
| PUT    | /api/employee/availability                 | `{"availability":"ON_LEAVE"}` | Change availability (ON_WORK / ON_LEAVE) |

### Customer (Requires X-Auth-Token from customer login)

| Method | URL                       | Body                                                                                          | Description       |
|--------|---------------------------|-----------------------------------------------------------------------------------------------|-------------------|
| POST   | /api/customer/couriers    | `{"receiverName":"Bob","destination":"Kochi","destinationPincode":682001,"weight":2.5}`       | Book a courier    |
| GET    | /api/customer/couriers    | —                                                                                             | View my couriers  |

---

## Authentication Flow

1. Call a login endpoint → receive a `token` in the response.
2. Pass the token in every subsequent request as a header:
   ```
   X-Auth-Token: <your-token-here>
   ```

---

## Original Logic Preserved

| Original (Console)                        | Spring Boot (REST)                              |
|-------------------------------------------|-------------------------------------------------|
| `AuthSystem` static ArrayList             | `UserAccount` JPA entity + `UserAccountRepository` |
| `employees.txt` / `customers.txt` / `couriers.txt` | H2 file-based database (`courierdb`)  |
| `trackCounter = 5000` (++trackCounter)    | JPA Sequence starting at 5001                  |
| `idCounter = 100` (++idCounter)           | JPA Sequence starting at 101                   |
| `employees.size() + 1` for empId         | JPA IDENTITY auto-generation                   |
| `findNearestEmployee(destPin)` algorithm  | Exact same algorithm in `CustomerService`       |
| `Payment.makePayment()` (no-op)           | Preserved as-is                                |
| `cost = weight * 50`                      | Preserved in `Courier` constructor             |
| `getDetails()`                            | Preserved and exposed in tracking response     |

---

## Cost Calculation

```
Cost = weight (kg) × Rs. 50
```
