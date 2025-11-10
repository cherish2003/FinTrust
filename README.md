# FinTrust - Internet Banking Application

A full-stack digital banking system built with **Spring Boot** and **React** + **TypeScript**.

## 🚀 Features

- **Customer Portal**
  - User registration and authentication (JWT)
  - Account management (Savings & Term Deposits)
  - Transactions (Deposit, Withdraw, Transfer)
  - Beneficiary management
  - Transaction history

- **Admin Portal**
  - Account approval workflow
  - Customer management
  - Transaction reports and analytics
  - Interest calculation
  - Dashboard with statistics

## 🛠️ Tech Stack

### Backend
- Java 21
- Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA
- MySQL 8
- Maven
- Swagger/OpenAPI

### Frontend
- React 18
- TypeScript
- Vite
- Tailwind CSS
- React Query
- Zustand (State Management)
- React Router
- Axios
- React Hot Toast

## 📦 Project Structure

```
fintrust/
├── backend/                 # Spring Boot Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/fintrust/
│   │   │   │   ├── config/         # Security & JWT Config
│   │   │   │   ├── controller/     # REST Controllers
│   │   │   │   ├── dto/            # Data Transfer Objects
│   │   │   │   ├── model/          # JPA Entities
│   │   │   │   ├── repository/     # JPA Repositories
│   │   │   │   └── service/        # Business Logic
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/                # React Application
│   ├── src/
│   │   ├── api/            # API Client
│   │   ├── components/     # Reusable Components
│   │   ├── pages/          # Page Components
│   │   ├── store/          # State Management
│   │   ├── utils/          # Helper Functions
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   ├── vite.config.ts
│   ├── tailwind.config.js
│   └── Dockerfile
│
└── docker-compose.yml
```

## 🚀 Getting Started

### Prerequisites
- Java 21
- Node.js 20+
- MySQL 8
- Maven 3.9+
- Docker (optional)

### Option 1: Run with Docker

1. Clone the repository
```bash
git clone <repository-url>
cd FinTrust
```

2. Start all services with Docker Compose
```bash
docker-compose up -d
```

3. Access the applications:
- Frontend: http://localhost:5173
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Option 2: Run Locally

#### Backend Setup

1. Create MySQL database (using the MySQL shell)
```sql
CREATE DATABASE IF NOT EXISTS fintrust;
```

2. Update `backend/src/main/resources/application.yml` with your database credentials if they differ from the defaults (root/password)

3. Run the backend
```bash
cd backend
mvn spring-boot:run
```

Backend will start on http://localhost:8080

#### Frontend Setup

1. Install dependencies
```bash
cd frontend
npm install
```

2. Start development server
```bash
npm run dev
```

Frontend will start on http://localhost:5173

## 📝 API Documentation

Once the backend is running, access the Swagger documentation at:
```
http://localhost:8080/swagger-ui.html
```

### Key Endpoints

#### Authentication
- `POST /api/auth/register` - Register new customer
- `POST /api/auth/login` - User login

#### Customer Operations
- `GET /api/customers/{id}/accounts` - Get customer accounts
- `GET /api/customers/{id}/transactions` - Get transaction history

#### Transactions
- `POST /api/transactions/deposit` - Deposit money
- `POST /api/transactions/withdraw` - Withdraw money
- `POST /api/transactions/transfer` - Transfer to another account

#### Admin Operations
- `POST /api/admin/accounts/{id}/approve` - Approve account
- `GET /api/admin/reports` - Generate reports

## 🔒 Security

- JWT-based authentication
- Password encryption with BCrypt
- Role-based access control (CUSTOMER/ADMIN)
- CORS configuration for frontend integration
- Input validation and sanitization

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm run test
```

## 📦 Build for Production

### Backend
```bash
cd backend
mvn clean package
java -jar target/fintrust-banking-app-1.0.0.jar
```

### Frontend
```bash
cd frontend
npm run build
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- Your Name - Initial work

## 🙏 Acknowledgments

- Spring Boot Documentation
- React Documentation
- Tailwind CSS
- GitHub Copilot

---

**FinTrust** - Secure Digital Banking 🏦
