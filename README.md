# Spring Boot E-commerce API with JUnit & Mockito Testing

A small Spring Boot REST API that manages **products** for an e-commerce catalogue.
It is built with a classic layered architecture (Controller → Service → Repository → MySQL)
so that every layer can be tested on its own with **JUnit 5** and **Mockito**.

---

## Table of contents

1. [Tech stack](#tech-stack)
2. [Project structure](#project-structure)
3. [Architecture](#architecture)
4. [Request flow](#request-flow)
5. [Data model](#data-model)
6. [API endpoints](#api-endpoints)
7. [Configuration](#configuration)
8. [Getting started](#getting-started)
9. [Testing strategy](#testing-strategy)
10. [Screenshots](#screenshots)
11. [Known issues and next steps](#known-issues-and-next-steps)

---

## Tech stack

| Concern            | Technology                                              |
|--------------------|---------------------------------------------------------|
| Language           | Java 17                                                 |
| Framework          | Spring Boot 4.2 (`spring-boot-starter-webmvc`)          |
| Persistence        | Spring Data JPA + Hibernate                             |
| Database           | MySQL 8 (`mysql-connector-j`)                           |
| Boilerplate        | Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`)     |
| Testing            | JUnit 5, Mockito, Spring Boot Test (`spring-boot-starter-webmvc-test`) |
| Build              | Maven (wrapper included: `mvnw` / `mvnw.cmd`)           |

---

## Project structure

```
SpringBootProjectWithJnuitMockitoTesting/
├── README.md
├── docs/screenshots/                 # Images used in this README
└── ecommerce/                        # The Spring Boot application (Maven module)
    ├── pom.xml                       # Dependencies and build plugins
    ├── mvnw, mvnw.cmd                # Maven wrapper - no local Maven install needed
    └── src/
        ├── main/
        │   ├── java/com/example/ecommerce/
        │   │   ├── EcommerceApplication.java      # Entry point (@SpringBootApplication)
        │   │   ├── controller/
        │   │   │   └── ProductController.java     # Web layer: HTTP <-> service
        │   │   ├── service/
        │   │   │   └── ProductService.java        # Business rules
        │   │   ├── repository/
        │   │   │   └── ProductRepository.java     # Spring Data JPA interface
        │   │   └── entity/
        │   │       └── Product.java               # JPA entity -> `product` table
        │   └── resources/
        │       └── application.properties         # DB + Hibernate configuration
        └── test/java/com/example/ecommerce/
            └── EcommerceApplicationTests.java     # Context-load smoke test
```

---

## Architecture

The application follows a **layered architecture**. Each layer only talks to the layer
directly below it, and dependencies are passed in through **constructor injection**.
This keeps each layer small and lets tests replace the layer below with a Mockito mock.

```mermaid
flowchart TB
    Client["Client<br/>(Postman / curl / frontend)"]

    subgraph App["Spring Boot application (embedded Tomcat :8080)"]
        direction TB
        DS["DispatcherServlet<br/>(Spring MVC front controller)"]
        C["ProductController<br/><i>controller</i><br/>HTTP ⇄ Java, status codes"]
        S["ProductService<br/><i>service</i><br/>business rules (unique name, not-found)"]
        R["ProductRepository<br/><i>repository</i><br/>JpaRepository&lt;Product, Long&gt;"]
        E["Product<br/><i>entity</i><br/>@Entity mapped by Hibernate"]
    end

    DB[("MySQL<br/>ecommerce_db.product")]

    Client -- "HTTP + JSON" --> DS
    DS --> C
    C -- "calls" --> S
    S -- "calls" --> R
    R -- "JPA / Hibernate SQL" --> DB
    E -. "maps to table" .-> DB
    C -. "uses" .-> E
    S -. "uses" .-> E
    R -. "manages" .-> E
```

### Layers and responsibilities

| Layer | Class | Responsibility | How it is tested |
|-------|-------|----------------|------------------|
| **Web / Controller** | `ProductController` | Maps HTTP requests to service calls, turns results into `ResponseEntity` with the correct status code (`200 OK`, `201 Created`). No business logic. | `@WebMvcTest` + `MockMvc`, with `ProductService` mocked (`@MockitoBean`). |
| **Service** | `ProductService` | Business rules: a product name must be unique; a missing product raises an error. | Plain JUnit 5 + Mockito: `@Mock ProductRepository`, `@InjectMocks ProductService`. No Spring, no DB. |
| **Repository** | `ProductRepository` | Data access. Spring Data JPA generates the implementation at runtime. `existsByName` is a *derived query* built from the method name. | `@DataJpaTest` against an embedded or test database. |
| **Entity** | `Product` | Plain JPA entity. Lombok generates getters, setters and the no-arg constructor. | Covered by repository tests. |
| **Bootstrap** | `EcommerceApplication` | Starts Spring, auto-configures MVC, JPA and the DataSource, scans the sub-packages for beans. | `@SpringBootTest` context-load test. |

### Dependency injection graph

```mermaid
flowchart LR
    Spring["Spring IoC container"] -- "creates proxy implementation" --> Repo["ProductRepository"]
    Spring -- "new ProductService(repo)" --> Svc["ProductService (@Service)"]
    Spring -- "new ProductController(service)" --> Ctrl["ProductController"]
    Repo --> Svc --> Ctrl
```

Because all dependencies arrive through constructors, a unit test can build the object graph
by hand: `new ProductService(mockRepository)` - no Spring context is needed.

---

## Request flow

### Create a product

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant C as ProductController
    participant S as ProductService
    participant R as ProductRepository
    participant DB as MySQL

    Client->>C: POST /{product}  { "name": "Laptop", "price": 999.99, "stock": 10 }
    C->>S: createProduct(product)
    S->>R: existsByName("Laptop")
    R->>DB: SELECT ... FROM product WHERE name = ?
    DB-->>R: false
    alt name already exists
        S-->>C: throw IllegalArgumentException("Product already exists")
        C-->>Client: 500 (no exception handler yet)
    else new name
        S->>R: save(product)
        R->>DB: INSERT INTO product (name, price, stock) VALUES (?, ?, ?)
        DB-->>R: generated id
        R-->>S: Product{id=1, ...}
        S-->>C: Product{id=1, ...}
        C-->>Client: 201 Created + JSON body
    end
```

### Get a product by id

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant C as ProductController
    participant S as ProductService
    participant R as ProductRepository
    participant DB as MySQL

    Client->>C: GET /1
    C->>S: getProductById(1)
    S->>R: findById(1)
    R->>DB: SELECT ... FROM product WHERE id = ?
    alt row found
        DB-->>R: row
        R-->>S: Optional[Product]
        S-->>C: Product
        C-->>Client: 200 OK + JSON body
    else no row
        DB-->>R: empty
        R-->>S: Optional.empty()
        S-->>C: throw RuntimeException("Product not found 1")
        C-->>Client: 500 (no exception handler yet)
    end
```

---

## Data model

```mermaid
erDiagram
    PRODUCT {
        BIGINT id PK "AUTO_INCREMENT (GenerationType.IDENTITY)"
        VARCHAR name "checked for uniqueness in ProductService"
        DOUBLE price "NOT NULL (primitive double)"
        INT stock "NOT NULL (primitive int)"
    }
```

Hibernate creates this table on start-up because `spring.jpa.hibernate.ddl-auto=update`.
The DDL it generates is visible in the start-up log (see [Screenshots](#screenshots)).

Example JSON representation:

```json
{
  "id": 1,
  "name": "Laptop",
  "price": 999.99,
  "stock": 10
}
```

---

## API endpoints

| Method | Path | Body | Success | Errors |
|--------|------|------|---------|--------|
| `GET`  | `/{id}` | - | `200 OK` + product JSON | Product not found → `RuntimeException` |
| `POST` | `/{product}` (any single path segment, e.g. `/new`) | Product JSON without `id` | `201 Created` + stored product JSON | Duplicate name → `IllegalArgumentException` |

> ⚠️ The endpoints are **not reachable yet**: `ProductController` is missing the
> `@RestController` annotation. See [Known issues](#known-issues-and-next-steps).

Example requests (once the controller is fixed):

```bash
curl -X POST http://localhost:8080/new \
     -H "Content-Type: application/json" \
     -d '{"name":"Laptop","price":999.99,"stock":10}'

curl http://localhost:8080/1
```

---

## Configuration

All settings live in [`ecommerce/src/main/resources/application.properties`](ecommerce/src/main/resources/application.properties).

| Property | Value | Meaning |
|----------|-------|---------|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/ecommerce_db` | MySQL database to use |
| `spring.datasource.username` / `password` | `root` / `root` | DB credentials - change for your machine |
| `spring.jpa.hibernate.ddl-auto` | `update` | Create / update tables from entities at start-up |
| `spring.jpa.show-sql` | `true` | Log every SQL statement |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-print the logged SQL |

Any property can be overridden on the command line without editing the file, for example
`--spring.datasource.password=secret` or `--server.port=9090`.

---

## Getting started

### Prerequisites

- JDK 17 or newer
- MySQL 8 running locally (or Docker)

### 1. Start MySQL

Either use an existing MySQL server and create the database:

```sql
CREATE DATABASE ecommerce_db;
```

or start one in Docker:

```bash
docker run -d --name ecommerce-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=ecommerce_db -p 3306:3306 mysql:8.4
```

### 2. Run the application

```bash
cd ecommerce
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`. The app starts on `http://localhost:8080`
and Hibernate creates the `product` table.

### 3. Run the tests

```bash
cd ecommerce
./mvnw test
```

`EcommerceApplicationTests` starts the full context, so MySQL must be running.

---

## Testing strategy

The project is set up for the classic **testing pyramid**:

```mermaid
flowchart TB
    E2E["@SpringBootTest<br/>full context + real DB<br/>(EcommerceApplicationTests)"]
    Slice["Slice tests<br/>@WebMvcTest (controller) / @DataJpaTest (repository)"]
    Unit["Unit tests - JUnit 5 + Mockito<br/>ProductService with a mocked ProductRepository"]
    E2E --- Slice --- Unit
    style Unit fill:#d4edda,stroke:#28a745
    style Slice fill:#fff3cd,stroke:#ffc107
    style E2E fill:#f8d7da,stroke:#dc3545
```

- **Many fast unit tests** at the bottom: the service is tested in isolation by mocking the repository.
- **Fewer slice tests** in the middle: only the web layer or only the JPA layer is loaded.
- **One or two full-context tests** at the top: they prove the whole application wires together.

Example unit test for the service layer (JUnit 5 + Mockito):

```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductService productService;

    @Test
    void createProduct_savesWhenNameIsNew() {
        Product product = new Product();
        product.setName("Laptop");
        when(productRepository.existsByName("Laptop")).thenReturn(false);
        when(productRepository.save(product)).thenReturn(product);

        Product saved = productService.createProduct(product);

        assertSame(product, saved);
        verify(productRepository).save(product);
    }

    @Test
    void createProduct_throwsWhenNameExists() {
        Product product = new Product();
        product.setName("Laptop");
        when(productRepository.existsByName("Laptop")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> productService.createProduct(product));
        verify(productRepository, never()).save(any());
    }

    @Test
    void getProductById_throwsWhenMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productService.getProductById(99L));
    }
}
```

---

## Screenshots

All screenshots come from a real run of this code against MySQL 8.4
(the run used `--server.port=18080`; the default port is `8080`).

### 1. Application start-up

Spring Boot starts Tomcat, finds the one JPA repository, opens a HikariCP connection pool to MySQL
and initialises Hibernate.

![Application start-up log](docs/screenshots/01-app-startup.png)

### 2. Hibernate creates the `product` table

With `ddl-auto=update`, Hibernate generates this DDL from the `Product` entity on the first start.

![Hibernate DDL](docs/screenshots/02-hibernate-ddl.png)

### 3. Tests passing

`./mvnw test` runs `EcommerceApplicationTests`, which loads the whole application context.

![Maven test run](docs/screenshots/03-tests-passing.png)

### 4. Resulting MySQL schema

![MySQL schema](docs/screenshots/04-mysql-schema.png)

### 5. Current API response

Calling the API today returns `404`, because `ProductController` is not a Spring bean yet
(see [Known issues](#known-issues-and-next-steps)).

![GET /1 returns 404](docs/screenshots/05-api-get-404.png)

---

## Known issues and next steps

The current code compiles and starts, but a few things must be fixed before the API is usable:

1. **Controller is not registered.** `ProductController` has no `@RestController` annotation,
   so Spring never creates it and both endpoints return `404`. Add `@RestController` and a
   base path such as `@RequestMapping("/api/products")`.
2. **POST path.** `@PostMapping("/{product}")` expects an unused path segment. Use
   `@PostMapping` (no path) so clients call `POST /api/products`.
3. **Error handling.** `RuntimeException` and `IllegalArgumentException` become `500`
   responses. Add a `@RestControllerAdvice` that maps "not found" to `404` and
   "already exists" to `409 Conflict`, ideally with custom exception classes.
4. **Validation.** Add `spring-boot-starter-validation` and constraints such as
   `@NotBlank name`, `@Positive price`, `@PositiveOrZero stock`.
5. **Unique name in the DB.** Add `@Column(unique = true)` on `name` so the database also
   enforces the rule (the `existsByName` check alone has a race condition).
6. **Unit tests.** Add `ProductServiceTest` (Mockito), `ProductControllerTest`
   (`@WebMvcTest`) and `ProductRepositoryTest` (`@DataJpaTest`) as described in
   [Testing strategy](#testing-strategy).
7. **Credentials.** Do not commit real DB passwords; use environment variables such as
   `SPRING_DATASOURCE_PASSWORD`.
8. **Unused imports.** `ProductController` imports `ProductRepository`, and `ProductService`
   imports Lombok annotations that it does not use.
