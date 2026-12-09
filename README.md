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
final protected void onCreate() {
    this.issueDate = LocalDate.now();
    this.expiryDate = this.issueDate.plusYears(1);
}
```

---

# 📚 Day 2: Business Logic, JPA Queries, Penalties & Production Internals

> **Quick Revision Guide** — Visual notes covering everything deeply debugged, understood, and implemented in the `Transaction` & `Card` modules.

---

## 1. Dependency Injection & The `@NoArgsConstructor` Trap

When Spring creates a `@Service` bean, it looks at the constructors to inject dependencies.

```text
❌ BROKEN (@NoArgsConstructor present)        ✅ WORKING (Single Constructor)
┌────────────────────────────────────┐        ┌────────────────────────────────────┐
│ @Service                           │        │ @Service                           │
│ @NoArgsConstructor  <-- TRAP!      │        │ public class TransactionService {  │
│ public class TransactionService {  │        │   private final Repo repo;         │
│   // Spring calls empty ()         │        │   private final CardService card;  │
│   // repo, card, book = NULL 💥    │        │   private final BookService book;  │
│ }                                  │        │   // Spring injects all 3 ✅       │
└────────────────────────────────────┘        └────────────────────────────────────┘
```

**Rule of Thumb:** Never put `@NoArgsConstructor` or `@Data` on a `@Service` class. Use a single constructor with all required dependencies.

---

## 2. Transaction Flow & Edge-Case Validation (`BORROW` vs `RETURN`)

Every loophole caught and fixed in `TransactionService.addTransaction()`:

```text
                        [ Incoming Request ]
                                 │
              ┌──────────────────┴──────────────────┐
              ▼                                     ▼
     Card & Expiry Check                       Book Check
  • card == null? ❌                        • book == null? ❌
  • now.isAfter(expiry)? ❌                 (Do NOT check stock <= 0 here!
    (NOT isBefore!)                          Zero-stock books must still
              │                              be allowed to RETURN!)
              └──────────────────┬──────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         ▼                       ▼                       ▼
     [ BORROW ]              [ RETURN ]              [ OTHER / NULL ]
  • hasActiveBook? ❌     • !hasActiveBook? ❌       • Block with
  • penalty > 0? ❌       • Wrong book ID? ❌          else-if! ❌
  • copies <= 0? ❌         (Checked via JPA)        (Never use blind
  ─────────────────       • Late? Add ₹10/day          else for RETURN)
  ✅ active = true        ─────────────────
  ✅ copies - 1           ✅ active = false
                          ✅ copies + 1
```

---

## 3. Spring Data JPA Derived Query Method (Deep Dive)

**Problem Solved:** How to verify if a student is returning the *exact* book they borrowed—**without altering the `Card` table schema**.

```java
Transaction findTopByCardIdOrderByIdDesc(Integer cardId);
```

### Anatomy of the Method Name
```text
 find    Top      By      CardId         OrderBy     Id      Desc
  │       │        │         │              │         │        │
SELECT  LIMIT 1  WHERE   card_id = ?     ORDER BY    id      DESC
```

### 4 Golden Rules Learned
| Rule | Example | Why It Matters |
| :--- | :--- | :--- |
| **1. Strict CamelCase** | `CardId` & `OrderByIdDesc` ✅<br>`cardId` & `OrderByidDesc` ❌ | Spring splits keywords on **Capital Letters**. Lowercase `id` makes Spring look for a field named `orderByidDesc` and crash! |
| **2. Direct vs Nested Fields** | `OrderByIdDesc` (Direct)<br>`ByCardId` (Nested) | Inside `TransactionRepository`, `id` belongs directly to `Transaction`. `card.id` is nested inside the `card` object. |
| **3. Positional Mapping** | `ByCardId(...)` $\leftarrow$ 1st arg | Conditions after `By` map strictly **left-to-right** to method parameters. |
| **4. Why `ORDER BY id DESC`?** | 1 Card $\rightarrow$ Many Rows | Even though `transaction.id` is unique, one `card_id` has multiple history rows. Sorting `DESC` + `Top` guarantees the **latest** `BORROW` row. |

---

## 4. Database Consistency with `@Transactional`

`addTransaction()` performs **3 separate DB writes**. Without `@Transactional`, a crash at Step 3 leaves the DB corrupted.

```text
  @Transactional (All-or-Nothing Atomic Unit)
 ┌─────────────────────────────────────────────┐
 │  1. cardService.save(card)                  │
 │  2. bookService.save(book)                  │──▶ All succeed?  ──▶ ✅ COMMIT
 │  3. transactionRepository.save(transaction) │──▶ Any Exception? ──▶ 🔄 ROLLBACK ALL
 └─────────────────────────────────────────────┘
```

---

## 5. Penalty System & Hibernate Entity Rules

### A. Entity Defaults & `@Builder` Trap (`Card.java`)
* **Java Initialization > `columnDefinition`:** Use `private Integer penalty = 0;` instead of `columnDefinition = "INT DEFAULT 0"` so Hibernate never sends `NULL` in `INSERT`.
* **Lombok `@Builder` + Hibernate Checklist:**
  ```java
  @Builder
  @NoArgsConstructor  // ✅ Mandatory for Hibernate to instantiate entities
  @AllArgsConstructor // ✅ Mandatory when combining @Builder + @NoArgsConstructor
  @Entity
  public class Card {
      @Builder.Default // ✅ Keeps default value 0 when using Card.builder()
      private Integer penalty = 0;
  }
  ```

### B. Penalty Calculation (`₹10 / day`)
```text
  Borrow Due Date: Dec 02     Return Date: Dec 05
  ChronoUnit.DAYS.between(dueDate, today) = 3 days
  Fine = 3 × ₹10 = ₹30  ──▶  card.setPenalty(card.getPenalty() + 30)
```

---

## 6. Real-World Spring & Jackson Gotchas Debugged

### 1. `@PathVariable` vs `@RequestParam`
| URL Style | Controller Annotation |
| :--- | :--- |
| `PATCH /api/card/rePayCardPenaltyAmount/2` | `@PatchMapping("/rePayCardPenaltyAmount/{id}")` + **`@PathVariable Integer id`** |
| `PATCH /api/card/rePayCardPenaltyAmount?id=2` | `@PatchMapping("/rePayCardPenaltyAmount")` + **`@RequestParam Integer id`** |

### 2. Why Misspelled JSON (`"payPanalty": 30`) Didn't Throw an Error
* By default, Spring Boot sets **`FAIL_ON_UNKNOWN_PROPERTIES = false`** in Jackson.
* Jackson ignores unknown keys (`payPanalty`) and leaves `payPenalty` as **`null`**.
* **Fix:** Enable `spring.jackson.deserialization.fail-on-unknown-properties=true` (or validate `!= null`).

### 3. Lombok `@Builder` Trap in `if-else`
```text
❌ WRONG (Creates & throws away a separate builder)
if (late) { TransactionResponseDto.builder().penalty("30"); } // Lost!
return TransactionResponseDto.builder().message("Success").build(); // penalty = null!

✅ RIGHT (Store in a variable, build ONCE at the end)
String penaltyMsg = "No penalty.";
if (late) { penaltyMsg = "Penalty is 30"; }
return TransactionResponseDto.builder().penalty(penaltyMsg).message("Success").build();
```

---

## 7. Live Server Internals: Does One User's Error Crash the App for Everyone?

Spring Boot's embedded **Tomcat** uses a **Thread-per-Request** model.

```text
                    ┌──▶ Thread-1 (User A) ──▶ NullPointerException 💥 ──▶ 500 Error (User A ONLY)
 [ Live Server ] ───┼──▶ Thread-2 (User B) ──▶ 200 OK ✅ (Unaffected)
                    └──▶ Thread-3 (User C) ──▶ 200 OK ✅ (Unaffected)
```

* **Normal Exceptions (`NullPointerException`, `RuntimeException`):** Only kill that single user's thread. Other users stay online.
* **What DOES crash the whole server?** `OutOfMemoryError` (RAM full), `StackOverflowError` (Infinite JSON recursion without `@JsonIgnore`), or DB going down.
* **Production Best Practice:** Use `@RestControllerAdvice` (Global Exception Handler) to return clean error messages without exposing stack traces.

# 📚 Day 3 (Dec 6, 2026): Lombok `@Builder` Internals, Jackson References & JPA Relationship Design

> **Quick Revision Guide** — Visual notes covering everything deeply understood and verified through real-time debugging in the Student Library Management System.

---

## 1. Lombok `@Builder` & `@Builder.Default` (Behind the Scenes)

### Why Default Values Become `null` Without `@Builder.Default`
When you add `@Builder`, Lombok generates a separate inner `UserBuilder` class that copies your field names—**NOT** their initial values.

```
❌ WITHOUT @Builder.Default                  ✅ WITH @Builder.Default
┌──────────────────────────────────┐         ┌──────────────────────────────────┐
│ private String role = "USER";    │         │ @Builder.Default                 │
│                                  │         │ private String role = "USER";    │
│ User.builder().build();          │         │                                  │
│   └─► new User(null) 💥          │         │ User.builder().build();          │
│       ("USER" is overwritten!)   │         │   └─► role = "USER" ✅ (Fallback)│
└──────────────────────────────────┘         │ User.builder().role("ADMIN")     │
                                             │   └─► role = "ADMIN" ✅ (Override)│
                                             └──────────────────────────────────┘
```

* **`@Builder.Default` vs `final`:** `final` locks a value forever. `@Builder.Default` is only a **backup/fallback value**—you can still override it via `.role("ADMIN")` or a setter later.
* **Why `.build()` at the end?** `User.builder()` only gives you a temporary basket (`UserBuilder`). Calling `.build()` packs everything inside the basket and returns the actual `User` object.

---

## 2. `@Builder` + Constructors + `@Data` Rules

| Annotation Combination | Result | Why? |
| :--- | :--- | :--- |
| `@Builder` alone | ✅ Works | Lombok auto-generates a package-private `AllArgsConstructor`. |
| `@Builder` + `@NoArgsConstructor` | ❌ **Compile Error** | Adding `@NoArgsConstructor` stops Lombok from generating `AllArgsConstructor`, which `@Builder` needs internally. |
| `@Builder` + `@NoArgsConstructor` + `@AllArgsConstructor` | ✅ **Best Practice** | Hibernate gets its required no-args constructor, and `@Builder` gets its all-args constructor. |
| `@Data` alone | ⚠️ No Builder | `@Data` = `@Getter` + `@Setter` + `@ToString` + `@EqualsAndHashCode` + `@RequiredArgsConstructor`. **`@Builder` is NOT included**—add it separately. |

---

## 3. Breaking Infinite Loops: `@JsonManagedReference` & `@JsonBackReference`

In bidirectional JPA entities (`Card` $\leftrightarrow$ `Transaction`), returning JSON causes a **`StackOverflowError`** because `Card` prints `Transaction`, which prints `Card`, forever.

```
Card (Parent - mappedBy)                      Transaction (Child - @JoinColumn)
┌──────────────────────────────┐              ┌──────────────────────────────┐
│ @OneToMany(mappedBy="card")  │   Prints     │ @ManyToOne                   │
│ @JsonManagedReference        │ ───────────► │ @JoinColumn(name="card_id")  │
│ List<Transaction> txList;    │              │ @JsonBackReference           │
└──────────────────────────────┘              │ Card card;  // 🚫 SKIPPED!   │
                                              └──────────────────────────────┘
```

### How It Actually Works
* **Serialization (Java $\rightarrow$ JSON / `GET`):**
  * Prints the `Card` and **every** `Transaction` in the list (`id: 1`, `id: 2`, `id: 3`...).
  * Inside each `Transaction`, `@JsonBackReference` **skips the `card` field completely** so it never loops back to `Card`.
* **Deserialization (JSON $\rightarrow$ Java / `POST` & `PUT`):**
  * Both annotations work as a **pair** so Jackson automatically links the child's `card` reference back to the parent `Card` when receiving nested JSON.
* **Multiple Bidirectional Relationships on One Entity:**
  * If `Card` has two child lists (`Transaction` and `Reward`), give each pair a matching custom name so Jackson doesn't get confused:
    * Parent: `@JsonManagedReference("card-tx")` $\leftrightarrow$ Child: `@JsonBackReference("card-tx")`
    * Parent: `@JsonManagedReference("card-rewards")` $\leftrightarrow$ Child: `@JsonBackReference("card-rewards")`

---

## 4. JPA Relationships: Unidirectional vs Bidirectional (`@JoinColumn` & `mappedBy`)

### What Each Annotation Actually Does
* **`@ManyToOne` (Child / Owning Side):** By default, always creates a **Foreign Key column** inside the Child table (`Transaction`).
* **`@JoinColumn(name = "card_id")`:** Works just like `@Column`, but for Foreign Keys—lets you customize the FK column name and constraints (`nullable = false`).
* **`@OneToMany` WITHOUT `mappedBy` (Trap!):** Because a single row in `Card` cannot hold multiple `transaction_id` values, JPA falls back to creating an **unwanted 3rd Join Table (`card_transactions`)**.
* **`@OneToMany(mappedBy = "card")` (Parent / Inverse Side):** Tells Hibernate: *"Do NOT create a new table or column. I am already mapped by the `card` field inside `Transaction`."*

### Industry Decision Matrix

| Setup | Child (`Transaction`) | Parent (`Card`) | DB Schema & JSON Behavior |
| :--- | :--- | :--- | :--- |
| **1. Unidirectional (90% Industry Default)** | `@ManyToOne` + `@JoinColumn` | ❌ **Nothing** (No `List<Transaction>`) | Cleanest! Only `card_id` FK in `Transaction`. **Zero infinite loops** (no Jackson annotations needed). |
| **2. Bidirectional** | `@ManyToOne` + `@JoinColumn` | `@OneToMany(mappedBy = "card")` | Shares the same `card_id` FK. Use only when you need `CascadeType.ALL` or small child lists. Requires `@JsonManagedReference` / `@JsonBackReference`. |
| **3. Broken Mapping (Avoid)** | `@ManyToOne` + `@JoinColumn` | `@OneToMany` (missing `mappedBy`) | 💥 Creates an unnecessary 3rd Join Table. |

---

## 5. `CascadeType.ALL` — When to Use vs When to Avoid

Cascade always flows **Parent $\rightarrow$ Child** (never Child $\rightarrow$ Parent).

```
✅ USE CascadeType.ALL (Dependent / Weak Child)
   Student ──► LibraryCard     (No Student = Card has no meaning → Delete both)
   Order   ──► OrderItem       (No Order   = Items have no meaning → Delete both)

❌ AVOID CascadeType.ALL (Independent / Master Entity)
   Department ──► Student      (Deleting IT Dept must NOT wipe out 500 students!)
   Author     ──► Book         (Deleting a Book must NOT delete the Author!)
```

* **Deleting in Unidirectional setups:** Since the Parent doesn't hold a child list, simply delete children first in the Service layer (faster bulk SQL delete):
  ```java
  transactionRepository.deleteByCardId(cardId);
  cardRepository.deleteById(cardId);
  ```
  
# 📚 Day 4 (Dec 8, 2026): Pagination, Java Streams, DTO Mapping & Native `@Query`

> **Quick Revision Guide** — Visual notes covering Spring Data Pagination, Java 8 Streams & Collections, Hibernate ID migration traps, and custom Native SQL queries.

---

## 1. Spring Boot Pagination & Sorting (`Pageable` & `Page<T>`)

Instead of fetching 1 Million rows at once (`findAll()`), Pagination fetches small chunks using SQL `LIMIT` and `OFFSET`.

```
Client Request:  GET /api/student/all?page=1&size=5&sort=name,asc
                                        │      │       │
           PageableHandlerMethodArgumentResolver (Spring Magic ✨)
                                        │
                                        ▼
        SQL: SELECT * FROM student ORDER BY name ASC LIMIT 5 OFFSET 5;
                                        │
                                        ▼
        ┌─────────────────── Page<StudentResponseDto> ───────────────────┐
        │  content: [5 StudentResponseDto objects]                       │
        │  totalElements: 100  |  totalPages: 20  |  number: 1           │
        │  first: false        |  last: false                            │
        └────────────────────────────────────────────────────────────────┘
```

### Key Rules to Remember
* **0-Based Indexing:** `page=0` = 1st page (Records 1–10); `page=5` with `size=10` = Records 51–60.
* **Built-in URL Keys (Order doesn't matter, Key name matters):**
  * `page` (Default: `0`)
  * `size` (Default: `20` — override via `@PageableDefault(size = 10)` or `application.properties`)
  * `sort` (`fieldName,asc` or `fieldName,desc` — must match the **Java Entity field name**, not DB column name; otherwise throws `PropertyReferenceException`).
* **DoS Protection (Unbounded Pagination):** Never blindly trust user `size=100000`. Always cap it:
  ```properties
  spring.data.web.pageable.default-page-size=10
  spring.data.web.pageable.max-page-size=50
  ```
* **`@RequestParam` vs `@PathVariable`:**
  * `@PathVariable` (`/students/5`) $\rightarrow$ Identifying a **specific resource** (ID = 5).
  * `@RequestParam` (`/students?page=0&size=10`) $\rightarrow$ **Optional modifiers** (pagination, sorting, filtering).
* **Manual `PageRequest` (When using separate `@RequestParam`):**
  ```java
  Sort sort = orderBy.equalsIgnoreCase("desc")
          ? Sort.by(sortBy).descending()
          : Sort.by(sortBy).ascending();
  Pageable pageable = PageRequest.of(page, size, sort);
  return studentRepository.findAll(pageable);
  ```

---

## 2. Clean DTO Mapping: Static Factory Method + `page.map()`

Avoid repeating `.builder()` boilerplate in every service method by placing a `static fromEntity()` method inside the Response DTO.

```java
public static StudentResponseDto fromEntity(Student student) {
    return StudentResponseDto.builder()
            .id(student.getId())
            .name(student.getName())
            .cardId(student.getCard() != null ? student.getCard().getId() : null)
            .build();
}
```

* **Why `static`?** At conversion time, you don't have a `StudentResponseDto` object yet—only a `Student` entity. Making it `static` lets you call `StudentResponseDto.fromEntity(student)` directly without creating a dummy empty object.
* **Why doesn't `static` complain about non-static fields?** Because `fromEntity()` doesn't touch `this.id` directly—it calls `.builder()...build()`, which creates a **brand-new object** and sets fields on it.
* **Method Reference (`::`) Shortcut:**
  ```java
  // Lambda form:
  return studentPage.map(student -> StudentResponseDto.fromEntity(student));

  // Method Reference shortcut (Exact same behavior):
  return studentPage.map(StudentResponseDto::fromEntity);
  ```

---

## 3. Java Streams: Why `Page` Has `.map()` Directly While `List` Needs `.stream()`

```
List<Student>  ──► .stream() ──► Stream<Student> ──► .map(...) ──► Stream<Dto> ──► .toList() ──► List<Dto>
                   (Pipeline)                        (Intermediate)                (Terminal)

Page<Student>  ──► .map(...) ──► Page<Dto>  (Preserves totalPages, totalElements, pageNumber! ✅)
```

| Type | How to Transform | Why? |
| :--- | :--- | :--- |
| `List<T>` / `Set<T>` | `list.stream().map(...).toList()` | Legacy Java 1.2 collections; `.stream()` is a `default` method in `Collection` interface (Java 8). |
| `Page<T>` | `page.map(...)` | Spring Data built `.map()` directly into `Page` so pagination metadata isn't lost. |
| `Optional<T>` | `optional.map(...)` | Java 8 container for 0 or 1 item; has `.map()` built-in. |

### Stream Terminal Operations & List Mutability Trap

| How List is Created | `add()` / `remove()` | `set()` (Modify value) | Notes |
| :--- | :---: | :---: | :--- |
| `new ArrayList<>()` | ✅ Yes | ✅ Yes | Fully modifiable. |
| `List.of(10, 20)` / `stream.toList()` | ❌ Error | ❌ Error | **Immutable** (Java 9+ / 16+). `null` not allowed in `List.of()`. |
| `Arrays.asList(arr)` | ❌ Error | ✅ Yes | **Fixed-size view** backed by the original array (changes reflect in both!). |
| `stream.collect(Collectors.toList())` | ✅ Yes | ✅ Yes | Modifiable `ArrayList` (Use `Collectors.toCollection(ArrayList::new)` for guaranteed `ArrayList`). |
| `new ArrayList<>(List.of(10, 20))` | ✅ Yes | ✅ Yes | Creates an independent modifiable copy. |

---

## 4. Hibernate ID Strategy Trap: `AUTO` $\rightarrow$ `IDENTITY`

Switching an existing MySQL table from `GenerationType.AUTO` to `GenerationType.IDENTITY` causes:
> 💥 `SQLException: Field 'id' doesn't have a default value`

* **Why?** `AUTO` used a separate `student_seq` table and created `id` **without** `AUTO_INCREMENT`. Switching to `IDENTITY` makes Hibernate stop sending `id` in `INSERT`, expecting MySQL's `AUTO_INCREMENT` to generate it—and `ddl-auto=update` will **not** alter an existing primary key!
* **Fix in MySQL:**
  ```sql
  ALTER TABLE student MODIFY id INT NOT NULL AUTO_INCREMENT;
  DROP TABLE IF EXISTS student_seq;
  ```

---

## 5. Custom Native SQL with `@Query` & `@Param`

```java
@Query(
    value = "SELECT * FROM transaction WHERE transaction_type = 'BORROW' AND card_id = :cardId ORDER BY id DESC LIMIT 1",
    nativeQuery = true
)
Optional<Transaction> findLatestBorrowTransaction(@Param("cardId") Integer cardId);
```

* **`value`:** Holds the actual query string (JPQL by default, or raw SQL if `nativeQuery = true`).
* **`nativeQuery = true`:** Tells Spring Data JPA: *"Don't parse this as JPQL/Java class names—send this raw MySQL query directly to the database!"* (Required for MySQL-specific syntax like `LIMIT 1`).
* **`:cardId` & `@Param("cardId")`:** Binds the Java method parameter to the named placeholder `:cardId` in the query.
* **SQL Pitfall Fixed:** Never write `SELECT * ... GROUP BY card_id` (violates MySQL `ONLY_FULL_GROUP_BY`). For a single card's latest borrow, filter with `WHERE card_id = :cardId ORDER BY id DESC LIMIT 1`.
  
# 📚 Day 5 (Dec 9, 2026): Spring Boot AI Integration, `RestTemplate`, `ResponseEntity` & `JsonNode`

> **Quick Revision Guide** — Visual notes covering external REST API integration (Google Gemini AI), request/response handling, Jackson `JsonNode`, and real-world Spring Boot traps debugged in `AIService` & `BookController`.

## 1. External API Integration Architecture (`RestTemplate.exchange()`)

Instead of calling Google Gemini from the browser (which exposes your API key), Spring Boot acts as a secure backend proxy.

```
[ Postman / Frontend ]
         │  GET /api/book/ai-description/{id}   (API Key is 100% HIDDEN! 🔒)
         ▼
[ BookController ] ──► [ AIService ] ──► [ BookService ] (Fetch Book Name from MySQL)
                             │
                             │  POST https://generativelanguage.googleapis.com/.../gemini-3.5-flash-lite:generateContent?key=AIza...
                             │  Headers: Content-Type: application/json
                             │  Body:    { "contents": [ { "parts": [ { "text": "Prompt + BookName" } ] } ] }
                             ▼
                     [ Google Gemini API ]
                             │
                             │  ResponseEntity<JsonNode> (200 OK + Nested JSON)
                             ▼
                Extract text via JsonNode (.path() -> .asText())
                             │
                             ▼
             Return Clean 2-3 Line Book Description ✅

```

### Key Takeaways on `RestTemplate` & Security

* **One Method for Everything:** `restTemplate.exchange(url, HttpMethod.POST, entity, JsonNode.class)` handles `GET`, `POST`, `PUT`, and `DELETE`.

* **Headers (`HttpHeaders`):**

  * `POST`/`PUT` $\rightarrow$ Needs `Content-Type: application/json` (tells server we are sending JSON).

  * `GET` $\rightarrow$ No body, so `HttpEntity` can be `null` unless `Authorization` / API Key header is required.

* **API Key Security:** Never put API keys in Frontend (React/JS) or push `application.properties` to public GitHub. Passing `?key=` from Spring Boot over **HTTPS** is encrypted and invisible to the client browser.

* **Spring Boot 4 / Framework 7.1 Note:** `RestTemplate` is now marked **deprecated** — `RestClient` (`RestClient.create()`) is the modern replacement!

## 2. Building Nested JSON Cleanly (`Map.of()` & `List.of()`)

Google Gemini expects a 3-layer schema (`contents` $\rightarrow$ `parts` $\rightarrow$ `text`) to support multi-turn chat history and multimodal inputs (text + images).

```
// Clean Java 9+ Static Factory Methods (No String escaping or .formatted() headaches!)
Map<String, Object> requestBody = Map.of(
    "contents", List.of(
        Map.of("parts", List.of(
            Map.of("text", prompt + book.getName())
        ))
    )
);
HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

```

| Method | JSON Equivalent | Important Rule | 
| ----- | ----- | ----- | 
| `Map.of(k1, v1, k2, v2)` | `{ "k1": "v1", "k2": "v2" }` | Must always have **even** number of arguments (Key-Value pairs). Immutable. | 
| `List.of(item1, item2)` | `[ item1, item2 ]` | Ordered JSON Array. Add multiple parts (e.g., Text + Image) separated by commas. | 
| `HttpEntity<T>` | HTTP Request Parcel | `<T>` matches whatever body type you wrap (`<String>`, `<Map>`, `<Dto>`). | 

## 3. Spring Boot Traps Caught & Fixed Today 🐛

| Trap / Error | Why It Happened | Fix | 
| ----- | ----- | ----- | 
| **`?key=null` in URL** | `url = baseUrl + "?key=" + api` ran at **class instantiation**, *before* Spring injected `@Value`! | Keep `baseUrl` at class level; build `finalUrl = url + "?key=" + api` **inside the method**. | 
| **`@Value` Compile Error** | IntelliJ auto-imported `lombok.Value` instead of Spring's `@Value`. | Import `org.springframework.beans.factory.annotation.Value`. | 
| **`final` + `@Value` Error** | `final` fields must be assigned in the constructor, not after via field injection. | Remove `final` on `@Value` fields (or inject via constructor). | 
| **Double-Wrapped Response** | Returning `ResponseEntity.ok(response)` wrapped a `ResponseEntity` inside another `ResponseEntity`. | Unwrap with `ResponseEntity.ok(response.getBody())`. | 
| **Gemini `404 Not Found`** | `models/gemini-2.5-flash` was retired for new users. | Updated model endpoint to `models/gemini-3.5-flash-lite`. | 

## 4. `ResponseEntity<T>` Deep Dive

`ResponseEntity<T>` gives full control over **Status Code + Headers + Body**.

```
Strict Builder Order:
ResponseEntity.status(HttpStatus.OK)   ──►   .header("App-Version", "1.0")   ──►   .body(data);
        (1. Status / Shortcut)                 (2. Optional, chainable)             (3. Implicitly calls .build()!)

```

* **Shortcuts:** `ResponseEntity.ok(data)` is identical to `ResponseEntity.status(HttpStatus.OK).body(data)`. Other shortcuts: `.badRequest()`, `.notFound()`, `.noContent()`, `.created(uri)`.

* **Why `.build()` is only needed without a body:** `.body(data)` internally finishes and returns the `ResponseEntity`. When sending no body (e.g., `ResponseEntity.notFound().build()`), you must call `.build()` manually.

* **Reading an Incoming Response:** `response.getBody()`, `response.getStatusCode()`, `response.getHeaders()`.

## 5. Parsing JSON: `Map`/`List` Casting vs `JsonNode` 🌳

### Why `Map<String, Object>` Is Painful

`Map.get("candidates")` returns a generic `Object` — Java's strict type safety forces ugly nested casting `((Map)((List)...))`, which easily throws `ClassCastException` or `NullPointerException`.

### The Clean Solution: Jackson `JsonNode` (Peeling Layer by Layer)

```
// Swap Map.class -> JsonNode.class in restTemplate.exchange()
String description = response.getBody()
        .path("candidates").get(0)
        .path("content")
        .path("parts").get(0)
        .path("text").asText();

```

| Method | Behavior When Key/Index Is Missing | Safe from NPE? | 
| ----- | ----- | ----- | 
| `.path("key")` | Returns a **`MissingNode`** (`node.isMissingNode() == true`) | ✅ Yes | 
| `.get("key")` | Returns Java **`null`** (Must check `node == null`, NOT `node.isNull()`!) | ❌ No | 
| `.get(5)` (on Array) | Returns Java **`null`** (Does **NOT** throw `IndexOutOfBoundsException`!) | ⚠️ Check `null` | 
| `.isNull()` | Returns `true` **only** when JSON explicitly has `{"author": null}` | ✅ Yes (with `.path()`) | 
| `.asText("default")` | Converts to `String` (or returns `"default"` if missing) | ✅ Yes | 
| `.asInt(-1)` | Converts to `int`; returns `0` (or `-1` default) if text is `"abc"` — **no exception!** | ✅ Yes | 
| `.has()`, `.isArray()`, `.size()` | Inspect structure & array length before reading | ✅ Yes | 

*(IntelliJ Productivity Shortcuts learned: `.castvar` for auto-casting, `Ctrl + Alt + V` to extract variables, `Ctrl + Alt + L` to reformat code).*