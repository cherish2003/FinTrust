Perfect ⚡ — here’s the **`docs/copilot-instructions.md`** file for your project **FinTrust**.

This file acts as a **coding blueprint** for GitHub Copilot (or any AI development agent).
It provides *clear task breakdowns*, *file-level guidance*, and *naming conventions* so the agent can automatically scaffold your **React + Spring Boot Internet Banking App** from end to end.

---

# 🤖 **Copilot Instructions — FinTrust Internet Banking Application**

**Purpose:**
Guide the GitHub Copilot agent to build the **FinTrust full-stack banking system** — including backend (Spring Boot + MySQL) and frontend (React + Tailwind + ShadCN).

---

## 🧠 **Project Summary**

FinTrust is a secure digital banking system with customer and admin portals.
It allows users to register, manage bank accounts, and perform transactions, while admins oversee approvals, interest calculation, and reporting.

---

## 🧩 **1. Global Architecture**

```
fintrust/
├── backend/         # Spring Boot REST API
└── frontend/        # React + TypeScript + Tailwind UI
```

* **Frontend:** React (Vite, TypeScript, Tailwind, ShadCN)
* **Backend:** Java 21, Spring Boot, JPA, MySQL
* **Database:** MySQL
* **Security:** JWT (Spring Security)
* **Integration:** REST API (Axios + React Query)

---

## 🏗️ **2. Backend Instructions**

### 📁 Directory: `backend/src/main/java/com/fintrust/`

#### 🧱 **Step 1 — Setup**

* Create a new Spring Boot project using Maven.

* Add dependencies:
  `spring-boot-starter-web`, `spring-boot-starter-data-jpa`,
  `spring-boot-starter-security`, `jjwt`, `mysql-connector-j`, `lombok`, `springdoc-openapi-ui`, `spring-boot-starter-test`.

* Configure application.yml:

  ```yaml
  spring:
    datasource:
      url: jdbc:mysql://localhost:3306/fintrust?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
      username: root
      password: password
    jpa:
      hibernate:
        ddl-auto: update
      show-sql: true
    application:
      name: fintrust-banking-app
  jwt:
    secret: mysecretkey123
    expiration: 86400000
  ```

---

#### 📦 **Step 2 — Package Structure**

```
com.fintrust
├── controller/
├── service/
├── repository/
├── model/
├── config/
└── dto/
```

---

#### 🧩 **Step 3 — Entities (model/)**

Copilot should generate:

* `User.java` → username, email, password, role (CUSTOMER/ADMIN)
* `Customer.java` → name, email, phone, address, linkedAccounts
* `Account.java` → accountNumber, balance, type (SAVINGS/TERM), status
* `Transaction.java` → amount, type (DEPOSIT/WITHDRAW/TRANSFER), timestamp
* `Beneficiary.java` → name, accountNumber, ifscCode, linkedCustomerId
* `Nominee.java` → name, relation, linkedAccount
* `Admin.java` → adminId, username, email

Use `@Entity`, `@OneToMany`, and `@ManyToOne` appropriately.

---

#### 🔐 **Step 4 — Security (config/)**

* Use **Spring Security + JWT**.
* Files to create:

  * `JwtAuthFilter.java`
  * `JwtUtils.java`
  * `SecurityConfig.java`
  * `UserDetailsServiceImpl.java`

Ensure:

* `/api/auth/**` is public.
* Other routes require valid JWT tokens.
* Role-based access:

  * `/api/admin/**` → ADMIN only
  * `/api/customers/**` → CUSTOMER only

---

#### 🚀 **Step 5 — Controllers**

1. **AuthController.java**

   * `/api/auth/register`
   * `/api/auth/login`
2. **CustomerController.java**

   * `/api/customers/{id}/accounts`
   * `/api/customers/{id}/transactions`
3. **TransactionController.java**

   * `/api/transactions/deposit`
   * `/api/transactions/withdraw`
   * `/api/transactions/transfer`
4. **AdminController.java**

   * `/api/admin/accounts/{id}/approve`
   * `/api/admin/reports`

Each controller should use `@RestController`, `@RequestMapping`, and inject services using `@Autowired`.

---

#### ⚙️ **Step 6 — Services & Repositories**

* Define service interfaces (`IUserService`, `IAccountService`, etc.)
* Implement logic in service classes (`AccountServiceImpl.java`, `TransactionServiceImpl.java`).
* Use `JpaRepository` for data persistence.

---

#### 🧪 **Step 7 — Testing**

* Add JUnit + Mockito tests for:

  * Authentication flow
  * Account creation
  * Transaction consistency

---

#### 🧰 **Step 8 — Swagger**

Expose Swagger UI at `/swagger-ui.html` using:

```java
springdoc:
  api-docs:
    path: /api-docs
```

---

## 💻 **3. Frontend Instructions**

### 📁 Directory: `frontend/`

#### 🧱 **Step 1 — Setup**

Use Vite to initialize:

```bash
npm create vite@latest frontend -- --template react-ts
```

Install dependencies:

```bash
npm i axios react-router-dom @tanstack/react-query tailwindcss shadcn-ui react-hook-form zod lucide-react react-hot-toast recharts
```

Initialize Tailwind:

```bash
npx tailwindcss init -p
```

---

#### 🧩 **Step 2 — Folder Structure**

```
src/
├── components/
├── pages/
├── hooks/
├── context/
├── utils/
└── App.tsx
```

---

#### 🎨 **Step 3 — UI Libraries**

* Use **Tailwind CSS** for base styling.
* Use **ShadCN/UI** for components:

  * Buttons, Tables, Dialogs, Input Fields, Cards.
* Use **Lucide Icons** for icons.
* Use **Recharts** for transaction analytics on Admin dashboard.

---

#### 📄 **Step 4 — Core Pages**

| Page                  | Components                              | Description                 |
| --------------------- | --------------------------------------- | --------------------------- |
| **Login**             | LoginForm                               | JWT login                   |
| **Register**          | RegisterForm                            | New customer signup         |
| **CustomerDashboard** | AccountCard, TransactionTable           | View balances, transactions |
| **TransactionPage**   | DepositForm, WithdrawForm, TransferForm | Perform operations          |
| **BeneficiaryPage**   | BeneficiaryList, AddBeneficiaryModal    | Manage beneficiaries        |
| **AdminDashboard**    | AccountApprovalTable, ReportChart       | Admin approval & reports    |

---

#### 🔐 **Step 5 — Auth Handling**

* Store JWT token in `localStorage`.
* Create Axios instance in `utils/axiosClient.ts` with Authorization header.
* Protect routes using custom `PrivateRoute` wrapper.

---

#### ⚙️ **Step 6 — API Integration**

Use React Query for data fetching:

```ts
const { data, isLoading } = useQuery(['accounts'], () =>
  axiosClient.get('/api/customers/1/accounts')
);
```

Implement all major endpoints:

* `/api/auth/register`
* `/api/auth/login`
* `/api/transactions/*`
* `/api/admin/*`

---

#### 🧾 **Step 7 — State Management**

Use **Zustand** or **Redux Toolkit**:

* Store user session
* Manage global balance and transactions state

---

#### 🔔 **Step 8 — Notifications**

Use **React Hot Toast** for:

* Success messages after transactions
* Error alerts for failed requests

---

#### 📊 **Step 9 — Charts (Admin Reports)**

Use Recharts for:

* Monthly deposit/withdraw trends
* Active user analytics
* Account-type distribution (PieChart)

---

#### 🧪 **Step 10 — Testing**

* Use React Testing Library + Jest
* Test form validation, routing, and API calls.

---

## 🐳 **4. DevOps Instructions**

* Add `docker-compose.yml`:

  ```yaml
  services:
    db:
      image: mysql:8.0
      environment:
        MYSQL_ROOT_PASSWORD: password
        MYSQL_DATABASE: fintrust
      ports:
        - "3306:3306"
    backend:
      build: ./backend
      ports:
        - "8080:8080"
      depends_on:
        - db
    frontend:
      build: ./frontend
      ports:
        - "5173:5173"
      depends_on:
        - backend
  ```

* Add `.github/workflows/build.yml` for CI/CD with Maven + npm builds.

---

## ✅ **5. Final Deliverables**

* Fully functional backend and frontend.
* JWT-secured login and role-based dashboards.
* CRUD + Transaction consistency.
* Swagger API docs.
* Dockerized deployment.

---

## 🧭 **6. Agent Behavior Summary**

* Generate backend first, ensure `/api/**` endpoints pass Postman tests.
* Then build React UI components and pages.
* Integrate APIs with Axios + React Query.
* Add styling and UI polish last.
* Test everything with mock data before final deployment.

---

✅ **End of Instructions.**
**File name:** `/docs/copilot-instructions.md`
**Purpose:** Teach AI agent to scaffold and build FinTrust autonomously.

-