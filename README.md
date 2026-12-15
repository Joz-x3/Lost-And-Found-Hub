# Lost and Found Hub

> **Report it. Find it. Verify it. Return it.**

A centralized, verification-driven campus Lost-and-Found management web application built with **Spring Boot**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, **Bootstrap 5**, and **MySQL**.

---

## Overview

In busy college campuses, lost-and-found handling is often scattered across physical registers and informal chat groups without searchability or ownership verification. **Lost and Found Hub** consolidates lost-item reports and found-item registrations into a single structured digital registry while protecting personal privacy:

- **Privacy-Preserving Public Listings:** Public found-item listings display only general recognition details (category, color, campus zone). Sensitive identifiers (wallet contents, ID numbers, serial codes, hidden marks) are stored confidentially and visible only to campus administrators.
- **Structured Ownership Verification:** Claimants submit private ownership proof when claiming a found item.
- **Administrator Verification Dashboard:** Authorized staff compare claimant answers side-by-side against confidential item records before approving claims and logging physical handovers.
- **In-App Notifications & Lifecycle Tracking:** Tracks each item through `LOST / FOUND → CLAIM_PENDING → VERIFIED → RETURNED` with automatic user alerts.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend Framework** | Spring Boot 4.2.0 (Java 21) |
| **Web & Templating** | Spring Web MVC, Thymeleaf, Bootstrap 5 |
| **Security** | Spring Security (BCrypt, Role-Based Access Control) |
| **Persistence** | Spring Data JPA, Hibernate ORM |
| **Database** | MySQL 8+ |
| **Build Tool** | Apache Maven |

---

## Project Structure

```text
src/main/java/com/capstone/lostfound/
├── DemoApplication.java              # Spring Boot entry point
├── config/
│   ├── DataInitializer.java          # Seeds demo accounts & sample Lost Wallet scenario
│   └── SecurityConfig.java           # Role-based access & form login configuration
├── controller/
│   ├── AdminController.java          # Admin verification dashboard & handover actions
│   ├── AuthController.java           # Home, login, registration & user dashboard
│   ├── ClaimController.java          # Ownership claim submission & tracking
│   ├── FoundItemController.java      # Found item registration, search & detail view
│   ├── GlobalModelAttributes.java    # Injects current user & unread alert count
│   ├── LostItemController.java       # Lost item reporting, search, edit & close
│   └── NotificationController.java   # In-app notification alerts
├── entity/
│   ├── ClaimRequest.java
│   ├── FoundItem.java
│   ├── LostItem.java
│   ├── Notification.java
│   └── User.java
├── repository/
│   ├── ClaimRequestRepository.java
│   ├── FoundItemRepository.java
│   ├── LostItemRepository.java
│   ├── NotificationRepository.java
│   └── UserRepository.java
└── service/
    ├── ClaimService.java
    ├── CustomUserDetailsService.java
    ├── FoundItemService.java
    ├── LostItemService.java
    ├── NotificationService.java
    └── UserService.java
```

---

## Getting Started

### Prerequisites
- **JDK 21+**
- **MySQL Server 8.0+**
- **Eclipse IDE / IntelliJ IDEA** (or Maven CLI)

### 1. Configure Database
Update `src/main/resources/application.properties` with your MySQL credentials if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/lostfounddb?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=admin
```

### 2. Run the Application
**Using Maven Wrapper:**
```bash
./mvnw spring-boot:run
```
*(On Windows: `mvnw.cmd spring-boot:run`)*

**Using Eclipse IDE:**
1. **File → Import → Maven → Existing Maven Projects** and select the project folder.
2. Right-click `DemoApplication.java` → **Run As → Java Application**.

Open your browser at `http://localhost:8080` (or the configured `server.port`).

---

## Pre-Seeded Demo Accounts

On first startup, `DataInitializer` seeds sample accounts and the *Lost Wallet* demonstration workflow:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Student (Owner)** | `arjun@college.edu` | `student123` |
| **Student (Finder)** | `priya@college.edu` | `student123` |
| **Campus Admin** | `admin@college.edu` | `admin123` |

---

## Team — Batch 1 (Guide: Ashwath Sir)

- **Beno Jacinth Raj N** (Team Lead)
- **Indhumathi D**
- **Hari S**
- **Johith R**
- **Abinaya**
