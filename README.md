# 📚 Student Library Management System

![Java](https://img.shields.io/badge/Java-24-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x%20%2F%204.x-brightgreen?style=for-the-badge&logo=springboot)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-Hibernate-blue?style=for-the-badge&logo=hibernate)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

> A hands-on Spring Boot backend project built with a **minimalist, logic-driven database design**—focusing purely on core JPA relationships, entity lifecycle callbacks, and real-world business logic rather than bloated, unused fields.

---

## 🗺️ Project Architecture & ER Diagram

Our database consists of **4 core entities** designed to handle student membership, book inventory, and borrow/return transactions cleanly:

```mermaid
erDiagram
    STUDENT ||--|| CARD : "owns (1:1)"
    CARD ||--o{ TRANSACTION : "performs (1:N)"
    BOOK ||--o{ TRANSACTION : "involved in (1:N)"

    STUDENT {
        Integer id PK
        String name
    }

    CARD {
        Integer id PK
        Integer student_id FK
        LocalDate issue_date
        LocalDate expiry_date
    }

    BOOK {
        Integer id PK
        String name
        LocalDate publishing_date
        Integer available_copies
    }

    TRANSACTION {
        Integer id PK
        Integer card_id FK
        Integer book_id FK
        LocalDate transaction_date
        LocalDate due_date
        Enum transaction_type
    }
```

### 📂 Project Structure
```text
src/main/java/com/naveen/student_library_management_system_app/
├── controller/       # REST API endpoints (Upcoming)
├── enums/            # TransactionType (BORROW, RETURN)
├── model/            # JPA Entities (Student, Card, Book, Transaction)
├── repository/       # Spring Data JPA Repositories (Upcoming)
├── service/          # Business Logic Layer (Upcoming)
└── StudentLibraryManagementSystemAppApplication.java
```

---

## 📅 Learning Log

---

### 🚀 Day 1: Project Setup, ER Design, JPA Relationships & Lifecycle Callbacks

#### 1. ⚙️ Troubleshooting Spring Boot DataSource Startup
When `spring-boot-starter-data-jpa` is added to `pom.xml`, Spring Boot requires a valid database configuration on startup.
* **Error Encountered:** `Failed to configure a DataSource: 'url' attribute is not specified and no embedded datasource could be configured.`
* **Fix:** Added the MySQL driver (`mysql-connector-j`) and configured `spring.datasource.url`, `username`, `password`, and `spring.jpa.hibernate.ddl-auto=update` in `application.properties`.

---

#### 2. 🧠 Logic-Driven Schema Design
Instead of adding unused fields (like phone numbers or author bios), every column was chosen to power a specific business rule:
| Entity | Key Functional Fields | Business Logic Purpose |
| :--- | :--- | :--- |
| **Student** | `id`, `name` | Core student identity. |
| **Card** | `issueDate`, `expiryDate` | Validates whether a library card is expired before issuing a book. |
| **Book** | `availableCopies` | Tracks multiple copies of the same book (`-1` on borrow, `+1` on return) instead of a simple `boolean`. |
| **Transaction** | `transactionDate`, `dueDate`, `transactionType` | Tracks `BORROW` / `RETURN` history and enables late-return fine calculation. |

---

#### 3. 🔗 JPA Relationships & Foreign Key Placement

##### 🏆 Golden Rule: Where does the Foreign Key go?
1. **In `@OneToOne` (`Student` ↔ `Card`):** Put the Foreign Key in the **dependent (child)** table. A `Student` can exist without a `Card`, but a `Card` cannot exist without a `Student`. Therefore, `student_id` is placed inside the `Card` table.
2. **In `@OneToMany` / `@ManyToOne` (`Card` ↔ `Transaction` & `Book` ↔ `Transaction`):** SQL columns cannot store arrays/lists of IDs. Since one `Card` (or `Book`) can have *many* transactions, the Foreign Keys (`card_id`, `book_id`) **always** go on the **`@ManyToOne`** side (`Transaction`).

##### 💡 OOP vs. SQL in Hibernate
In raw SQL, we store a Foreign Key as a simple integer (`student_id`). In Hibernate/JPA, we map the **entire Java Object** (`private Student student;`):
```java
// Direct object navigation without manual SQL joins!
String studentName = card.getStudent().getName();
```

##### 🧩 Relationship Annotations Cheat Sheet
| Annotation | Placed In | Field Type | Purpose |
| :--- | :--- | :--- | :--- |
| `@OneToOne` | `Card` (Owner) & `Student` | Single Object (`Student` / `Card`) | Links one student to one card. |
| `@ManyToOne` | `Transaction` (Owner) | Single Object (`Card` / `Book`) | Many transactions belong to one card/book. |
| `@OneToMany` | `Card` & `Book` (Parent) | **`List<Transaction>`** | One card/book has a list of many transactions. |

> [!WARNING]
> **Container Rule:** On the `@OneToMany` side, the field type **must** be a Collection (`List<Transaction>` or `Set<Transaction>`), never a single object. Otherwise, Hibernate throws: `'One To Many' attribute type should be a container`.

##### 🔄 Bidirectional Mapping (`mappedBy`) & Cascading (`CascadeType.ALL`)
* **Bidirectional (`mappedBy`):** Adding `@OneToOne(mappedBy = "student")` in `Student` allows us to access `student.getCard()` from the `Student` side **without creating an extra column** in the `student` table.
* **Cascading (`cascade = CascadeType.ALL`):** Automatically propagates operations (`SAVE`, `UPDATE`, `DELETE`) from the Parent entity to the Child entity. For example, saving or deleting a `Student` automatically saves or deletes their `Card`.

##### 🏷️ `@JoinColumn` & Hibernate Naming Strategy
* **Automatic `camelCase` → `snake_case`:** Hibernate automatically converts Java field names like `availableCopies` into SQL column names like `available_copies`.
* **Customizing with `@JoinColumn`:** We only need `@JoinColumn(name = "card_id")` when we want to explicitly control the Foreign Key column name in the database.

---

#### 4. 📅 Modern Java Date API (`java.time.LocalDate`)
Avoid the legacy `java.util.Date` class. Modern Spring Boot apps use **`LocalDate`**:
```java
LocalDate today = LocalDate.now();            // Current date
LocalDate nextYear = today.plusYears(1);      // +1 Year (e.g., Card Expiry)
LocalDate dueDate = today.plusDays(15);       // +15 Days (e.g., Book Return Due)
LocalDate nextMonth = today.plusMonths(1);    // +1 Month
LocalDate yesterday = today.minusDays(1);     // -1 Day
```

---

#### 5. ⚡ JPA Lifecycle Callbacks (`@PrePersist` & `@PreUpdate`)
Instead of manually setting dates every time in the Service layer, JPA Lifecycle Callbacks automatically run logic right before database operations:

* **`@PrePersist`**: Triggered automatically **before a new row is inserted** into the database.
* **`@PreUpdate`**: Triggered automatically **before an existing row is updated** in the database.
* **`@CreationTimestamp`** *(Hibernate-specific)*: An alternative annotation that auto-populates a creation timestamp, though `@PrePersist` with `LocalDate.now()` gives us full flexibility to calculate `expiryDate` or `dueDate` at the same time.

```java
@PrePersist
protected void onCreate() {
    this.issueDate = LocalDate.now();
    this.expiryDate = this.issueDate.plusYears(1);
}
```

---

## 🛠️ Upcoming Milestones (Day 2+)
- [ ] Create Spring Data JPA Repositories (`StudentRepository`, `CardRepository`, `BookRepository`, `TransactionRepository`).
- [ ] Build Service Layer with Business Logic (Card expiry check, 1-book limit, stock updates, fine calculation).
- [ ] Expose REST APIs via Controllers and test with Postman.