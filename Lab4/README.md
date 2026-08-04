# CSE 456 – Lab 04

github link: https://github.com/haunguyenk12/CSE456_Lab4.git


## 1. Setup Steps

### Prerequisites
- **Java 21** (JDK 21 or later)
- **Apache Maven** 3.9+
- **MySQL Server** 8.0+

### Step 1 – Clone the Repository
```bash
git clone https://github.com/haunguyenk12/CSE456_Lab4.git
cd Lab4
```

### Step 2 – Create the MySQL Database
```sql
CREATE DATABASE cse456_lab04
```

### Step 3 – Configure Database Connection
Copy the example properties file and update your credentials:
```bash
cp src/main/resources/hibernate.properties.example src/main/resources/hibernate.properties
```
Edit `hibernate.properties` and replace `YOUR_PASSWORD_HERE` with your MySQL password. Adjust the port and database name if needed.

### Step 4 – Build the Project
```bash
mvn clean compile
```

### Step 5 – Run the Application
Run `edu.eiu.cse456.lab04.presentation.Main` from your IDE, or:
```bash
mvn exec:java -Dexec.mainClass="edu.eiu.cse456.lab04.presentation.Main"
```

---

## 2. Database Configuration

| Property | Value |
|---|---|
| Driver | `com.mysql.cj.jdbc.Driver` |
| URL | `jdbc:mysql://localhost:3306/cse456_lab04` |
| Dialect | `org.hibernate.dialect.MySQLDialect` |
| Schema generation | `hibernate.hbm2ddl.auto=update` (auto-creates tables) |

Hibernate automatically generates 4 tables: `customers`, `products`, `invoices`, `invoice_items`.

> **Note:** Do not commit `hibernate.properties` with real passwords. Use `hibernate.properties.example` as a template.

---

## 3. Package Structure

```
edu.eiu.cse456.lab04
├── config/                          # Spring & Hibernate configuration
│   ├── AppConfig.java               # @ComponentScan, @Primary PaymentMethod bean
│   └── HibernateConfig.java         # SessionFactory @Bean
│
├── entity/                          # JPA entities (persistent data)
│   ├── Customer.java                # id, fullName, email (unique), phone
│   ├── Product.java                 # id, name, price, stockQuantity
│   ├── Invoice.java                 # id, invoiceDate, customer, items, totalAmount, paymentMethod, paymentStatus
│   ├── InvoiceItem.java             # id, invoice, product, quantity, unitPrice, lineTotal
│   └── PaymentStatus.java           # Enum: PENDING, PAID, FAILED
│
├── repository/                      # Data access interfaces
│   ├── CustomerRepository.java      # save(), findById()
│   ├── ProductRepository.java       # save(), findById()
│   ├── InvoiceRepository.java       # save(), findById()
│   └── impl/                        # Hibernate implementations
│       ├── CustomerRepositoryImpl.java
│       ├── ProductRepositoryImpl.java
│       └── InvoiceRepositoryImpl.java
│
├── service/                         # Business logic
│   ├── InvoiceServiceInterface.java # Interface for invoice operations
│   ├── InvoiceService.java          # Creates invoices, validates, calculates totals
│   ├── PaymentServiceInterface.java # Interface for payment operations
│   ├── PaymentService.java          # Processes payment via injected strategy
│   ├── CustomerService.java         # Customer CRUD operations
│   ├── CustomerServiceImpl.java     # Customer service implementation
│   ├── ProductService.java          # Product CRUD operations
│   └── ProductServiceImpl.java      # Product service implementation
│
├── payment/                         # Strategy Pattern implementations
│   ├── PaymentMethod.java           # Strategy interface: makePayment(), getMethodName()
│   ├── PaymentResult.java           # Value object: success + message
│   ├── CardPayment.java             # Credit/Debit Card strategy
│   ├── EWalletPayment.java          # E-Wallet strategy
│   ├── BankTransferPayment.java     # Bank Transfer strategy
│   └── CashPayment.java            # Cash strategy (demonstrates OCP)
│
├── exception/                       # Custom exceptions
│   ├── EntityNotFoundException.java
│   ├── InsufficientStockException.java
│   └── InvalidQuantityException.java
│
└── presentation/                    # Console UI (Presentation Layer)
    ├── Main.java                    # Application entry point
    ├── InvoicePrinter.java          # Formatted invoice display
    └── ValidationTestRunner.java    # Automated validation test cases
```

---

## 4. Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│  Main.java  │  InvoicePrinter.java  │  ValidationTestRunner  │
└──────┬──────────────┬───────────────────────┬────────────────┘
       │              │                       │
       ▼              ▼                       ▼
┌─────────────────────────────────────────────────────────────┐
│                      SERVICE LAYER                           │
│                                                              │
│  InvoiceService              PaymentService                  │
│  ┌──────────────────────┐    ┌───────────────────────────┐   │
│  │ • Validate customer  │    │ • Delegates to injected   │   │
│  │ • Validate products  │    │   PaymentMethod strategy  │   │
│  │ • Check stock        │    │ • Updates paymentStatus   │   │
│  │ • Calculate totals   │    │   (PAID / FAILED)         │   │
│  │ • Reduce stock       │    │ • Saves updated invoice   │   │
│  │ • Save invoice       │    └─────────┬─────────────────┘   │
│  └──────────┬───────────┘              │                     │
│             │                          │                     │
│  CustomerService    ProductService     │                     │
└──────┬──────────────┬──────────────────┼─────────────────────┘
       │              │                  │
       ▼              ▼                  ▼
┌─────────────────────────────────────────────────────────────┐
│                    REPOSITORY LAYER                          │
│                                                              │
│  CustomerRepositoryImpl  ProductRepositoryImpl               │
│  InvoiceRepositoryImpl                                       │
│  ┌──────────────────────────────────────────────────┐        │
│  │ Hibernate Session / Transaction management       │        │
│  │ persist() / merge() / get()                      │        │
│  └──────────────────────┬───────────────────────────┘        │
└─────────────────────────┼────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                     MySQL DATABASE                           │
│  customers │ products │ invoices │ invoice_items              │
└─────────────────────────────────────────────────────────────┘


              STRATEGY PATTERN (Payment)
┌─────────────────────────────────────────┐
│         <<interface>>                    │
│         PaymentMethod                    │
│  + makePayment(amount) : PaymentResult   │
│  + getMethodName() : String              │
└──────────┬──────────────────────────────┘
           │
     ┌─────┼──────────┬──────────────┐
     ▼     ▼          ▼              ▼
┌────────┐ ┌────────┐ ┌────────────┐ ┌──────────┐
│  Card  │ │EWallet │ │BankTransfer│ │   Cash   │
│Payment │ │Payment │ │  Payment   │ │ Payment  │
└────────┘ └────────┘ └────────────┘ └──────────┘
                                      ↑ OCP demo
```

---

## 5. Class Diagram

```
┌──────────────┐       ┌──────────────┐
│   Customer   │       │   Product    │
├──────────────┤       ├──────────────┤
│ id: Long     │       │ id: Long     │
│ fullName     │       │ name         │
│ email        │       │ price        │
│ phone        │       │ stockQuantity│
└──────┬───────┘       └──────┬───────┘
       │ 1                    │ 1
       │                      │
       │ *                    │ *
┌──────┴───────┐       ┌──────┴───────┐
│   Invoice    │ 1───* │ InvoiceItem  │
├──────────────┤       ├──────────────┤
│ id           │       │ id           │
│ invoiceDate  │       │ quantity     │
│ totalAmount  │       │ unitPrice    │
│ paymentMethod│       │ lineTotal    │
│ paymentStatus│       └──────────────┘
└──────────────┘

┌─────────────────────┐    ┌──────────────────────┐
│  <<interface>>       │    │    <<interface>>       │
│  PaymentMethod       │    │  CustomerRepository   │
├─────────────────────┤    │  ProductRepository    │
│ makePayment(amount) │    │  InvoiceRepository    │
│ getMethodName()     │    ├───────────────────────┤
└────────┬────────────┘    │ save(entity)          │
    ┌────┼────┬────┐       │ findById(id)          │
    ▼    ▼    ▼    ▼       └───────────┬───────────┘
  Card EWallet Bank Cash               │
                                       ▼
                               Hibernate Impls
```

---

## 6. Sample Console Output

```
Customer #1 and 5 products created.
[CardPayment] Processing card payment of 4660000 VND...
[CardPayment] Contacting card issuer... Approved!
Payment: Card payment of 4660000 VND completed successfully.

============================================================
INVOICE #1  |  2026-08-05 05:15:30
Customer: Nguyen Van An  |  an@example.com  |  0901234567
------------------------------------------------------------
Product                     Qty   Unit Price     Line Total
Mechanical Keyboard           2    850,000.00   1,700,000.00
USB-C Hub                     1    620,000.00     620,000.00
Webcam HD                     3    780,000.00   2,340,000.00
------------------------------------------------------------
TOTAL                                           4,660,000.00
Credit/Debit Card - PAID
============================================================

VALIDATION TESTS
PASS - Quantity = 0: Quantity must be greater than 0 for product ID: 1
PASS - Insufficient stock: Insufficient stock for product 'Monitor Stand'. Available: 25, Requested: 9999
PASS - Unknown customer: Customer not found with ID: 9999
PASS - Unknown product: Product not found with ID: 9999
```

---

## 7. Discussion Questions

### Q1: Are CardPayment, EWalletPayment, and BankTransferPayment part of the data-access layer? Explain where they should be placed and why.

**No**, they are **not** part of the data-access (repository) layer. They belong in a separate **`payment`** package that sits alongside the service layer.

**Reason:** These classes implement a **business strategy** (how to process a payment), not data persistence operations. The repository layer's responsibility is strictly database CRUD operations (save, findById, etc.) using Hibernate. Payment strategies simulate external payment processing (contacting card issuers, verifying e-wallet balances) which is business logic, not data access.

Placing them in the `payment` package maintains **Separation of Concerns**: repository classes handle persistence, while payment classes handle payment processing logic. This separation also makes the code easier to test — payment strategies can be unit tested without any database dependency.

### Q2: How do constructor injection and the PaymentMethod abstraction reduce coupling?

**Constructor injection** reduces coupling in two ways:
1. **Dependencies are explicit**: `PaymentService` declares exactly what it needs in its constructor (`PaymentMethod`, `InvoiceRepository`). There are no hidden dependencies via field injection or service locators.
2. **Spring manages the wiring**: `PaymentService` never calls `new CardPayment()` — it receives a `PaymentMethod` implementation from Spring. This means `PaymentService` has zero knowledge of which concrete payment class it uses.

**The `PaymentMethod` abstraction** (interface) reduces coupling because:
- `PaymentService` depends only on the **interface**, not on `CardPayment`, `EWalletPayment`, or any concrete class.
- Switching from card to e-wallet payment requires only changing the Spring configuration (`AppConfig`), **not** modifying `PaymentService`.
- New payment methods (e.g., `CashPayment`) can be added without touching any existing service code.

**Combined effect**: The application follows the **Dependency Inversion Principle** — high-level modules (PaymentService) depend on abstractions (PaymentMethod), not on low-level modules (CardPayment).

### Q3: How does the design satisfy the Single Responsibility Principle and Open-Closed Principle?

**Single Responsibility Principle (SRP):**
Each class has exactly one reason to change:
- **`InvoiceService`** — responsible only for creating and validating invoices (business rules: quantity > 0, stock check, total calculation). It does not process payments or print to the console.
- **`PaymentService`** — responsible only for processing payments through the injected strategy and updating payment status. It does not create invoices or interact with the user.
- **Repository implementations** — responsible only for database persistence (save, findById). They do not calculate totals or validate business rules.
- **`InvoicePrinter`** — responsible only for formatting and displaying invoice output.
- **`Main`** — responsible only for orchestrating the application flow and user interaction.

**Open-Closed Principle (OCP):**
The payment module is **open for extension** but **closed for modification**:
- `CashPayment` was added as a new payment strategy by simply creating a new class that implements `PaymentMethod` and annotating it with `@Component`.
- **No existing code was modified**: `PaymentService`, `CardPayment`, `EWalletPayment`, and `BankTransferPayment` remained unchanged.
- To use the new payment method, only the Spring configuration in `AppConfig` needs to reference it.

### Q4: Why is InvoiceItem preferable to a direct many-to-many relationship between Invoice and Product?

A direct `@ManyToMany` between Invoice and Product would only store the relationship (which products are on which invoice) but **cannot store per-line data** such as:
- **quantity** — how many units of this product were purchased
- **unitPrice** — the price at the time of purchase (products may change price later)
- **lineTotal** — the calculated total for this line (unitPrice × quantity)

`InvoiceItem` solves this by acting as an **association entity** (join table with extra columns):
- Each `InvoiceItem` records the `quantity`, `unitPrice` (snapshot at purchase time), and `lineTotal` for one product in one invoice.
- If the product's price changes later, existing invoices remain accurate because the `unitPrice` was captured at purchase time.
- This design allows querying individual line items, which is essential for sales reports and auditing.

**In summary**: `InvoiceItem` preserves purchase-time data integrity that a simple many-to-many join table cannot.

### Q5: What responsibilities must remain outside the Main class and repository layer?

**Outside Main (presentation layer):**
- **Business validation** (quantity > 0, stock check, price validation) → belongs in `InvoiceService`
- **Total calculation** (lineTotal, totalAmount) → belongs in `InvoiceService`
- **Payment processing** (delegating to PaymentMethod, updating status) → belongs in `PaymentService`
- **Hibernate Session/Transaction management** → belongs in repository implementations
- **Object construction** of services/repositories → managed by Spring IoC container, not `new` in Main

**Outside Repository layer:**
- **Business calculations** (lineTotal = unitPrice × quantity, totalAmount) → belongs in `InvoiceService`
- **Input validation** (quantity > 0, sufficient stock) → belongs in `InvoiceService`
- **Console printing / user interaction** → belongs in presentation layer (`Main`, `InvoicePrinter`)
- **Payment processing logic** → belongs in `PaymentService` and `PaymentMethod` implementations
- **Object creation decisions** (which PaymentMethod to use) → belongs in Spring configuration (`AppConfig`)

The key principle is: **each layer should only handle its own concern**. The repository layer handles persistence, the service layer handles business rules, and the presentation layer handles user interaction.

---

## 8. How to Switch Payment Strategy

To demonstrate OCP, change the `defaultPaymentMethod()` in `AppConfig.java`:

```java
// Option 1: Card Payment (default)
@Bean @Primary
public PaymentMethod defaultPaymentMethod() {
    return new CardPayment();
}

// Option 2: E-Wallet Payment
@Bean @Primary
public PaymentMethod defaultPaymentMethod() {
    return new EWalletPayment();
}

// Option 3: Cash Payment (OCP - added without modifying PaymentService)
@Bean @Primary
public PaymentMethod defaultPaymentMethod() {
    return new CashPayment();
}
```

No changes to `PaymentService` or any other class are needed.
